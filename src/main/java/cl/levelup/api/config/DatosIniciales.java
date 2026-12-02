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
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.core.io.ClassPathResource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DatosIniciales {
    @Bean
    ApplicationRunner datosDemo(CategoriaRepository categorias, ProductoRepository productos,
            UsuarioRepository usuarios, PasswordEncoder encoder, ObjectMapper mapper,
            @Value("${app.bootstrap-admin.email:}") String emailAdmin,
            @Value("${app.bootstrap-admin.password:}") String passwordAdmin,
            @Value("${app.bootstrap-admin.reset:false}") boolean resetAdmin,
            @Value("${app.bootstrap-admin.nombre:Administrador}") String nombreAdmin,
            @Value("${app.bootstrap-admin.apellido:}") String apellidoAdmin) {
        return args -> {
            List<ProductoDemo> catalogo = mapper.readValue(new ClassPathResource("catalogo-demo.json").getInputStream(), new TypeReference<List<ProductoDemo>>() {});
            if (categorias.count() == 0 && productos.count() == 0) {
                List<String> nombres = catalogo.stream().map(ProductoDemo::categoria).distinct().toList();
                for (String nombre : nombres) {
                    Categoria categoria = new Categoria(); categoria.setNombre(nombre);
                    categoria.setDescripcion("Productos de " + nombre); categorias.save(categoria);
                }
                for (ProductoDemo d : catalogo) {
                    Producto p = new Producto(); p.setCodigo(d.codigo()); p.setFabricante(d.fabricante());
                    p.setNombre(d.nombre()); p.setDescripcion(d.descripcion()); p.setPrecio(d.precio());
                    p.setStock(d.stock()); p.setImagenUrl(d.imagenUrl());
                    p.setCategoria(categorias.findByNombreIgnoreCase(d.categoria()).orElseThrow()); productos.save(p);
                }
            }
            if (!emailAdmin.isBlank() && !passwordAdmin.isBlank() && (resetAdmin || !usuarios.existsByEmailIgnoreCase(emailAdmin))) {
                Usuario admin = usuarios.findByEmailIgnoreCase(emailAdmin).orElseGet(Usuario::new);
                if (admin.getIdUsuario() != null && admin.getRol() != Rol.ADMINISTRADOR) {
                    throw new IllegalStateException("La cuenta configurada no es administradora.");
                }
                admin.setNombre(nombreAdmin); admin.setApellido(apellidoAdmin);
                admin.setEmail(emailAdmin.trim().toLowerCase()); admin.setPasswordHash(encoder.encode(passwordAdmin));
                admin.setRol(Rol.ADMINISTRADOR); admin.setActivo(true); usuarios.save(admin);
            }
        };
    }

    private record ProductoDemo(String codigo, String fabricante, String categoria, String nombre,
            BigDecimal precio, String descripcion, int stock, String imagenUrl) {}
}
