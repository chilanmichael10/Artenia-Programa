
package com.artenia.api.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    @Value("${artenia.jwt.secret}")
    private String clave;

    @Value("${artenia.jwt.expiration}")
    private long expiracion;

    private SecretKey obtenerClave() {
        return Keys.hmacShaKeyFor(
            io.jsonwebtoken.io.Decoders.BASE64.decode(clave)
        );
    }

    public String generarToken(String correo, String rol) {
        Date ahora = new Date();
        Date vencimiento = new Date(ahora.getTime() + expiracion);

        return Jwts.builder()
            .subject(correo)
            .claim("rol", rol)
            .issuedAt(ahora)
            .expiration(vencimiento)
            .signWith(obtenerClave())
            .compact();
    }

    public String extraerCorreo(String token) {
        return Jwts.parser()
            .verifyWith(obtenerClave())
            .build()
            .parseSignedClaims(token)
            .getPayload()
            .getSubject();
    }

    public boolean validarToken(String token) {
        try {
            extraerCorreo(token);
            return true;

        } catch (Exception e) {

            System.err.println(
                "JWT ERROR - Tipo: " + e.getClass().getSimpleName()
            );

            System.err.println(
                "JWT ERROR - Motivo: " + e.getMessage()
            );

            return false;
        }
    }
}
