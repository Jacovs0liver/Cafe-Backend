package cl.cafe.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

@Service
public class JwtService {
    private final SecretKey clave;
    private final long segundos;

    public JwtService(@Value("${cafe.jwt.secret}") String secreto, @Value("${cafe.jwt.access-seconds}") long segundos) {
        try {
            this.clave = Keys.hmacShaKeyFor(Base64.getDecoder().decode(secreto));
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("CAFE_JWT_SECRET debe ser Base64 de al menos 32 bytes aleatorios.");
        }
        if (segundos < 1 || segundos > 3600) throw new IllegalArgumentException("CAFE_ACCESS_SECONDS: utiliza 1 a 3600 segundos.");
        this.segundos = segundos;
    }
    public String generarToken(Long usuarioId, String sesionId, Instant ahora) {
        return Jwts.builder().issuer("cafe-api").subject(usuarioId.toString()).id(sesionId)
                .issuedAt(Date.from(ahora)).expiration(Date.from(ahora.plusSeconds(segundos)))
                .signWith(clave, Jwts.SIG.HS256).compact();
    }
    public Claims leerToken(String token) {
        return Jwts.parser().verifyWith(clave).requireIssuer("cafe-api").build().parseSignedClaims(token).getPayload();
    }
    public long duracion() {
        return segundos;
    }
}
