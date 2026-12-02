package cl.levelup.api.controller;
import cl.levelup.api.domain.Orden;
import cl.levelup.api.dto.OrdenRequest;
import cl.levelup.api.service.OrdenService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/v1/ordenes")
public class OrdenController {
    private final OrdenService servicio;
    public OrdenController(OrdenService servicio) { this.servicio=servicio; }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Orden comprar(@Valid @RequestBody OrdenRequest datos, Authentication auth) { return servicio.comprar(datos,auth == null ? null : auth.getName()); }
    @GetMapping @PreAuthorize("hasAnyRole('ADMINISTRADOR','VENDEDOR')") public List<Orden> listar() { return servicio.listar(null,false); }
    @GetMapping("/mias") @PreAuthorize("isAuthenticated()") public List<Orden> propias(Authentication auth) { return servicio.listar(auth.getName(),true); }
}
