package cl.levelup.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.util.Arrays;
import java.util.Base64;
import java.util.Map;
import java.security.SecureRandom;

@SpringBootApplication
public class LevelUpGamerApplication {
    public static void main(String[] args) {
        if (Arrays.asList(args).contains("--demo")) {
            var consola = System.console();
            if (consola == null) throw new IllegalStateException("Ejecuta el JAR en una terminal interactiva (o utiliza Iniciar-Demo.ps1).");
            char[] clave = consola.readPassword("Crea la contraseña de admin@levelup.cl (8-72 caracteres): ");
            if (clave == null || clave.length < 8 || clave.length > 72) throw new IllegalArgumentException("Longitud de contraseña inválida.");
            byte[] secreto = new byte[32]; new SecureRandom().nextBytes(secreto);
            var app = new SpringApplication(LevelUpGamerApplication.class);
            app.setDefaultProperties(Map.of("spring.profiles.active", "demo", "server.address", "127.0.0.1", "APP_ADMIN_EMAIL", "admin@levelup.cl", "APP_ADMIN_PASSWORD", new String(clave), "JWT_SECRET", Base64.getEncoder().encodeToString(secreto)));
            Arrays.fill(clave, '\0');
            app.run(Arrays.stream(args).filter(a -> !a.equals("--demo")).toArray(String[]::new));
        } else SpringApplication.run(LevelUpGamerApplication.class, args);
    }
}
