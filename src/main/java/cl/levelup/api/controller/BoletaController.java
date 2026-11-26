package cl.levelup.api.controller;

import cl.levelup.api.dto.BoletaRequest;
import cl.levelup.api.dto.BoletaResponse;
import cl.levelup.api.service.BoletaService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/boletas")
public class BoletaController {
    private final BoletaService boletas;
    public BoletaController(BoletaService boletas) { this.boletas = boletas; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BoletaResponse crear(@Valid @RequestBody BoletaRequest request) { return boletas.crear(request); }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = "bearerAuth")
    public List<BoletaResponse> listar() { return boletas.listar(); }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = "bearerAuth")
    public BoletaResponse obtener(@PathVariable Long id) { return boletas.obtener(id); }
}
