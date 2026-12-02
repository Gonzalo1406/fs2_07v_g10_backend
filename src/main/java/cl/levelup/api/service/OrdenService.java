package cl.levelup.api.service;
import cl.levelup.api.domain.Orden;
import cl.levelup.api.dto.OrdenRequest;
import cl.levelup.api.repo.OrdenRepository;
import cl.levelup.api.repo.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Service
public class OrdenService {
    private final OrdenRepository ordenes;
    private final ProductoRepository productos;
    private static final Map<String,Integer> OFERTAS = Map.of("JM001",15,"JM002",10,"AC001",20,"AC002",15);
    public OrdenService(OrdenRepository ordenes, ProductoRepository productos) { this.ordenes=ordenes; this.productos=productos; }
    @Transactional public Orden comprar(OrdenRequest datos, String titular) {
        var orden = new Orden();
        orden.setNumero(UUID.randomUUID().toString()); orden.setFecha(LocalDate.now()); orden.setTitular(titular);
        orden.setCliente(new Orden.Cliente(datos.nombre(), datos.apellidos(), datos.correo()));
        orden.setDireccion(new Orden.Direccion(datos.calle(), datos.departamento(), datos.region(), datos.comuna(), datos.indicaciones()));
        var cantidades = new TreeMap<String,Integer>();
        for (var item : datos.items()) cantidades.merge(item.codigo(), item.cantidad(), Integer::sum);
        boolean pagada = Math.random() >= .2;
        BigDecimal subtotal = BigDecimal.ZERO;
        for (var item : cantidades.entrySet()) {
            var producto = productos.buscarParaCompra(item.getKey()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Producto no encontrado."));
            if (producto.getStock() < item.getValue()) throw new ResponseStatusException(HttpStatus.CONFLICT,"Stock insuficiente para " + producto.getNombre());
            var precio = producto.getPrecio().multiply(BigDecimal.valueOf(100-OFERTAS.getOrDefault(producto.getCodigo(),0))).divide(BigDecimal.valueOf(100),0,RoundingMode.HALF_UP);
            orden.getItems().add(new Orden.Item(producto.getCodigo(),producto.getNombre(),precio,item.getValue()));
            subtotal = subtotal.add(precio.multiply(BigDecimal.valueOf(item.getValue())));
            if (pagada) producto.setStock(producto.getStock()-item.getValue());
        }
        String email = titular == null ? "" : titular.toLowerCase(Locale.ROOT);
        boolean duoc = email.endsWith("@duoc.cl") || email.endsWith("@duocuc.cl") || email.endsWith("@profesor.duoc.cl");
        BigDecimal descuento = duoc ? subtotal.multiply(new BigDecimal("0.20")).setScale(0,RoundingMode.HALF_UP) : BigDecimal.ZERO;
        orden.setSubtotal(subtotal); orden.setDescuento(descuento); orden.setTotal(subtotal.subtract(descuento));
        orden.setEstado(pagada ? "pagada" : "rechazada"); orden.setMotivo(pagada ? "" : "Pago simulado rechazado.");
        return ordenes.save(orden);
    }
    @Transactional(readOnly=true) public List<Orden> listar(String titular, boolean personal) {
        var lista = personal ? ordenes.findByTitularIgnoreCaseOrderByFechaDesc(titular) : ordenes.findAll();
        lista.forEach(o -> o.getItems().size()); return lista;
    }
}
