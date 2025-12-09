package com.concilia.ya.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.stream.Collectors;

@Component
public class JwtUtil {

    // ⚠️ En producción esto va a properties / env
    private static final String SECRET_KEY = "ESTA_ES_UNA_LLAVE_SECRETA_DEMO_SUPER_LARGA_1234567890";
    private static final long EXPIRACION_MILLIS = 1000 * 60 * 60 * 4; // 4 horas

    private final Key key;

    public JwtUtil() {
        this.key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
    }

    public String generarToken(CustomUserDetails userDetails) {
        long ahora = System.currentTimeMillis();

        String roles = userDetails.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .collect(Collectors.joining(","));

        return Jwts.builder()
                .setSubject(userDetails.getUsername())
                .claim("id", userDetails.getId())
                .claim("roles", roles)
                .setIssuedAt(new Date(ahora))
                .setExpiration(new Date(ahora + EXPIRACION_MILLIS))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public String obtenerUsername(String token) {
        return parseClaims(token).getBody().getSubject();
    }

    public boolean esTokenValido(String token, CustomUserDetails userDetails) {
        String username = obtenerUsername(token);
        return username.equals(userDetails.getUsername()) && !estaExpirado(token);
    }

    private boolean estaExpirado(String token) {
        Date expiration = parseClaims(token).getBody().getExpiration();
        return expiration.before(new Date());
    }

    private Jws<Claims> parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token);
    }
}
