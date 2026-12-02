package cl.levelup.api.config;

import cl.levelup.api.domain.Categoria;
import cl.levelup.api.domain.Producto;
import cl.levelup.api.domain.Rol;
import cl.levelup.api.domain.Usuario;
import cl.levelup.api.repo.CategoriaRepository;
import cl.levelup.api.repo.ProductoRepository;
import cl.levelup.api.repo.UsuarioRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DatosIniciales {
    @Bean
    ApplicationRunner datosDemo(CategoriaRepository categorias, ProductoRepository productos,
            UsuarioRepository usuarios, PasswordEncoder encoder,
            @Value("${app.bootstrap-admin.email:}") String emailAdmin,
            @Value("${app.bootstrap-admin.password:}") String passwordAdmin,
            @Value("${app.bootstrap-admin.nombre:Administrador}") String nombreAdmin,
            @Value("${app.bootstrap-admin.apellido:}") String apellidoAdmin) {
        return args -> {
            List<String> nombres = List.of("Videojuegos", "Consolas", "Accesorios", "Computacion", "Sillas Gamer", "Monitores");
            for (String nombre : nombres) {
                if (categorias.findByNombreIgnoreCase(nombre).isEmpty()) {
                    Categoria categoria = new Categoria(); categoria.setNombre(nombre);
                    categoria.setDescripcion("Productos de " + nombre); categorias.save(categoria);
                }
            }
            if (productos.count() == 0) {
                crearProducto(productos, categorias, "EA Sports FC 26", "Producto gamer: EA Sports FC 26", "59990.00", 18, "Videojuegos");
                crearProducto(productos, categorias, "PlayStation 5", "Producto gamer: PlayStation 5", "549990.00", 10, "Consolas");
                crearProducto(productos, categorias, "Mouse Logitech G502", "Producto gamer: Mouse Logitech G502", "49990.00", 29, "Accesorios");
                crearProducto(productos, categorias, "Teclado mecanico Gamer", "Producto gamer: Teclado mecanico Gamer", "69990.00", 15, "Computacion");
                crearProducto(productos, categorias, "Silla Gamer", "Producto gamer: Silla Gamer", "149990.00", 8, "Sillas Gamer");
                crearProducto(productos, categorias, "Monitor Gamer 144Hz", "Producto gamer: Monitor Gamer 144Hz", "189990.00", 12, "Monitores");
            }
            if (!emailAdmin.isBlank() && !passwordAdmin.isBlank() && !usuarios.existsByEmailIgnoreCase(emailAdmin)) {
                Usuario admin = new Usuario(); admin.setNombre(nombreAdmin); admin.setApellido(apellidoAdmin);
                admin.setEmail(emailAdmin.trim().toLowerCase()); admin.setPasswordHash(encoder.encode(passwordAdmin));
                admin.setRol(Rol.ADMINISTRADOR); admin.setActivo(true); usuarios.save(admin);
            }
        };
    }

    private static void crearProducto(ProductoRepository productos, CategoriaRepository categorias,
            String nombre, String descripcion, String precio, int stock, String nombreCategoria) {
        Categoria categoria = categorias.findByNombreIgnoreCase(nombreCategoria).orElseThrow();
        Producto p = new Producto(); p.setNombre(nombre); p.setDescripcion(descripcion);
        p.setPrecio(new BigDecimal(precio)); p.setStock(stock); p.setImagenUrl(""); p.setCategoria(categoria);
        productos.save(p);
    }
}
