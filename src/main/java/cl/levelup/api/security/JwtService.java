package cl.levelup.api.security;

import cl.levelup.api.domain.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private final SecretKey key;
    private final long accessMinutes;
    private final long refreshDays;

    public JwtService(@Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.access-minutes}") long accessMinutes,
            @Value("${app.jwt.refresh-days}") long refreshDays) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.accessMinutes = accessMinutes;
        this.refreshDays = refreshDays;
    }

    public String crearAccessToken(Usuario usuario) {
        return crearToken(usuario, "access", Instant.now().plus(accessMinutes, ChronoUnit.MINUTES));
    }

    public String crearRefreshToken(Usuario usuario) {
        return crearToken(usuario, "refresh", Instant.now().plus(refreshDays, ChronoUnit.DAYS), UUID.randomUUID().toString());
    }

    private String crearToken(Usuario usuario, String tipo, Instant vence) {
        return crearToken(usuario, tipo, vence, null);
    }

    private String crearToken(Usuario usuario, String tipo, Instant vence, String id) {
        Instant ahora = Instant.now();
        var token = Jwts.builder().subject(usuario.getEmail()).claim("rol", usuario.getRol().name())
                .claim("tipoToken", tipo).issuedAt(Date.from(ahora)).expiration(Date.from(vence));
        if (id != null) token.id(id);
        return token.signWith(key).compact();
    }

    public Claims leer(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }
}
