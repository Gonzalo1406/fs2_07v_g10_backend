package cl.levelup.api.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebController {
    @GetMapping({"/productos", "/producto/{codigo}", "/categorias", "/categorias/{nombre}", "/ofertas", "/blog", "/blog/{id}", "/nosotros", "/contacto", "/eventos", "/registro", "/login", "/perfil", "/carrito", "/checkout", "/compra-exitosa/{numero}", "/pago-error/{numero}", "/admin", "/admin/**"})
    public String app() { return "forward:/index.html"; }
}
