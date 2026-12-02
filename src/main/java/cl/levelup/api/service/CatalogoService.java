package cl.levelup.api.service;

import cl.levelup.api.domain.Categoria;
import cl.levelup.api.domain.Producto;
import cl.levelup.api.dto.CategoriaRequest;
import cl.levelup.api.dto.CategoriaResponse;
import cl.levelup.api.dto.ProductoRequest;
import cl.levelup.api.dto.ProductoResponse;
import cl.levelup.api.repo.CategoriaRepository;
import cl.levelup.api.repo.ProductoRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CatalogoService {
    private final CategoriaRepository categorias;
    private final ProductoRepository productos;
    public CatalogoService(CategoriaRepository categorias, ProductoRepository productos) { this.categorias = categorias; this.productos = productos; }

    public List<CategoriaResponse> listarCategorias() { return categorias.findAll().stream().map(CatalogoService::respuestaCategoria).toList(); }
    public CategoriaResponse obtenerCategoria(Long id) { return respuestaCategoria(buscarCategoria(id)); }
    public List<ProductoResponse> listarProductos() { return productos.findAll().stream().map(CatalogoService::respuestaProducto).toList(); }
    public ProductoResponse obtenerProducto(Long id) { return respuestaProducto(buscarProducto(id)); }

    @Transactional
    public CategoriaResponse crearCategoria(CategoriaRequest request) {
        String nombre = request.nombre().trim();
        if (categorias.existsByNombreIgnoreCase(nombre)) throw new ResponseStatusException(HttpStatus.CONFLICT, "La categoría ya existe.");
        Categoria categoria = new Categoria(); categoria.setNombre(nombre); categoria.setDescripcion(request.descripcion());
        return respuestaCategoria(categorias.save(categoria));
    }
    @Transactional
    public CategoriaResponse actualizarCategoria(Long id, CategoriaRequest request) {
        Categoria categoria = buscarCategoria(id); categoria.setNombre(request.nombre().trim()); categoria.setDescripcion(request.descripcion());
        return respuestaCategoria(categorias.save(categoria));
    }
    @Transactional
    public void eliminarCategoria(Long id) {
        Categoria categoria = buscarCategoria(id);
        if (productos.existsByCategoria_IdCategoria(id)) throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede eliminar una categoría que tiene productos.");
        categorias.delete(categoria);
    }

    @Transactional
    public ProductoResponse crearProducto(ProductoRequest request) { return guardarProducto(new Producto(), request); }
    @Transactional
    public ProductoResponse actualizarProducto(Long id, ProductoRequest request) { return guardarProducto(buscarProducto(id), request); }
    @Transactional
    public void eliminarProducto(Long id) { productos.delete(buscarProducto(id)); }

    private ProductoResponse guardarProducto(Producto producto, ProductoRequest request) {
        Categoria categoria = request.categoria().idCategoria() != null
                ? buscarCategoria(request.categoria().idCategoria())
                : categorias.findByNombreIgnoreCase(request.categoria().nombre().trim())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "La categoría indicada no existe."));
        producto.setNombre(request.nombre().trim()); producto.setDescripcion(request.descripcion());
        producto.setCodigo(request.codigo().trim().toUpperCase(java.util.Locale.ROOT)); producto.setFabricante(request.fabricante());
        producto.setPrecio(request.precio()); producto.setStock(request.stock());
        producto.setImagenUrl(request.imagenUrl() == null ? "" : request.imagenUrl().trim()); producto.setCategoria(categoria);
        return respuestaProducto(productos.save(producto));
    }

    private Producto buscarProducto(Long id) { return productos.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado.")); }
    private Categoria buscarCategoria(Long id) { return categorias.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada.")); }
    public static CategoriaResponse respuestaCategoria(Categoria c) { return new CategoriaResponse(c.getIdCategoria(), c.getNombre(), c.getDescripcion()); }
    public static ProductoResponse respuestaProducto(Producto p) {
        return new ProductoResponse(p.getIdProducto(), p.getCodigo(), p.getFabricante(), p.getNombre(), p.getDescripcion(), p.getPrecio(), p.getStock(), p.getImagenUrl(), respuestaCategoria(p.getCategoria()));
    }
}
