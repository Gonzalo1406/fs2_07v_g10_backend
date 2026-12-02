package cl.levelup.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import java.time.LocalDate;

public record RegistroRequest(
        @NotBlank @Size(max = 80) String nombre,
        @Size(max = 80) String apellido,
        @NotBlank @Email @Size(max = 180) String email,
        @NotBlank @Size(min = 8, max = 72) String password,
        @NotNull @Past LocalDate fechaNacimiento,
        @Size(max=40) String codigoReferido) {}
