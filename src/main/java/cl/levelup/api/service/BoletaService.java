package cl.levelup.api.service;

import cl.levelup.api.domain.Boleta;
import cl.levelup.api.domain.BoletaItem;
import cl.levelup.api.domain.Producto;
import cl.levelup.api.dto.BoletaRequest;
import cl.levelup.api.dto.BoletaResponse;
import cl.levelup.api.repo.BoletaRepository;
import cl.levelup.api.repo.ProductoRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BoletaService {
    private static final BigDecimal DESCUENTO_DUOC = new BigDecimal("0.20");
    private static final DateTimeFormatter PREFIJO_NUMERO = DateTimeFormatter.ofPattern("yyyyMMdd");
    private final BoletaRepository boletas;
    private final ProductoRepository productos;

    public BoletaService(BoletaRepository boletas, ProductoRepository productos) {
        this.boletas = boletas;
        this.productos = productos;
    }

    @Transactional
    public BoletaResponse crear(BoletaRequest request) {
        String estado = request.estado().trim().toLowerCase(Locale.ROOT);
        if (!estado.equals("pagada") && !estado.equals("rechazada")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El estado debe ser pagada o rechazada.");
        }

        LocalDate fecha = LocalDate.now();
        String prefijo = fecha.format(PREFIJO_NUMERO);
        String numero = prefijo + String.format(Locale.ROOT, "%04d", boletas.countByNumeroStartingWith(prefijo) + 1);
        Boleta boleta = new Boleta();
        boleta.setNumero(numero);
        boleta.setEstado(estado);
        boleta.setMotivo("pagada".equals(estado) ? "" : texto(request.motivo()));
        boleta.setFecha(fecha);
        boleta.setClienteNombre(request.cliente().nombre().trim());
        boleta.setClienteApellidos(request.cliente().apellidos().trim());
        boleta.setClienteCorreo(request.cliente().correo().trim().toLowerCase(Locale.ROOT));
        boleta.setDireccionCalle(request.direccion().calle().trim());
        boleta.setDireccionDepartamento(texto(request.direccion().departamento()));
        boleta.setDireccionRegion(request.direccion().region().trim());
        boleta.setDireccionComuna(request.direccion().comuna().trim());
        boleta.setDireccionIndicaciones(texto(request.direccion().indicaciones()));

        BigDecimal subtotal = BigDecimal.ZERO;
        for (BoletaRequest.Item itemRequest : request.items()) {
            Long idProducto = convertirCodigo(itemRequest.codigo());
            Producto producto = productos.buscarParaVenta(idProducto)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto " + itemRequest.codigo() + " no encontrado."));
            if ("pagada".equals(estado) && producto.getStock() < itemRequest.cantidad()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock insuficiente para " + producto.getNombre() + ".");
            }

            BigDecimal precioUnitario = producto.getPrecio();
            subtotal = subtotal.add(precioUnitario.multiply(BigDecimal.valueOf(itemRequest.cantidad())));
            BoletaItem detalle = new BoletaItem();
            detalle.setCodigo(String.valueOf(producto.getIdProducto()));
            detalle.setNombre(producto.getNombre());
            detalle.setPrecio(precioUnitario);
            detalle.setCantidad(itemRequest.cantidad());
            boleta.agregarItem(detalle);

            if ("pagada".equals(estado)) {
                producto.setStock(producto.getStock() - itemRequest.cantidad());
                productos.save(producto);
            }
        }

        BigDecimal tasaDescuento = esCorreoDuoc(boleta.getClienteCorreo()) ? DESCUENTO_DUOC : BigDecimal.ZERO;
        BigDecimal descuento = subtotal.multiply(tasaDescuento).setScale(0, RoundingMode.HALF_UP);
        boleta.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
        boleta.setDescuento(descuento.setScale(2, RoundingMode.HALF_UP));
        boleta.setTotal(subtotal.subtract(descuento).setScale(2, RoundingMode.HALF_UP));
        return respuesta(boletas.save(boleta));
    }

    @Transactional(readOnly = true)
    public List<BoletaResponse> listar() {
        return boletas.findAllByOrderByFechaDescNumeroDesc().stream().map(BoletaService::respuesta).toList();
    }

    @Transactional(readOnly = true)
    public BoletaResponse obtener(Long id) {
        Boleta boleta = boletas.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Boleta no encontrada."));
        return respuesta(boleta);
    }

    private Long convertirCodigo(String codigo) {
        try { return Long.valueOf(codigo); }
        catch (NumberFormatException ex) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Código de producto inválido: " + codigo); }
    }

    private static boolean esCorreoDuoc(String correo) {
        return correo.endsWith("@duoc.cl") || correo.endsWith("@duocuc.cl") || correo.endsWith("@profesor.duoc.cl");
    }

    private static String texto(String valor) { return valor == null ? "" : valor.trim(); }

    private static BoletaResponse respuesta(Boleta boleta) {
        var cliente = new BoletaResponse.Cliente(boleta.getClienteNombre(), boleta.getClienteApellidos(), boleta.getClienteCorreo());
        var direccion = new BoletaResponse.Direccion(boleta.getDireccionCalle(), boleta.getDireccionDepartamento(),
                boleta.getDireccionRegion(), boleta.getDireccionComuna(), boleta.getDireccionIndicaciones());
        var items = boleta.getItems().stream().map(item -> new BoletaResponse.Item(
                item.getCodigo(), item.getNombre(), item.getPrecio(), item.getCantidad())).toList();
        return new BoletaResponse(boleta.getIdBoleta(), boleta.getNumero(), boleta.getEstado(), boleta.getMotivo(),
                boleta.getFecha(), cliente, direccion, items, boleta.getSubtotal(), boleta.getDescuento(), boleta.getTotal());
    }
}
