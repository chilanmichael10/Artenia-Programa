
package com.artenia.api.security;

import com.artenia.api.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    public JwtAuthenticationFilter(
        JwtService jwtService,
        UsuarioRepository usuarioRepository
    ) {
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(
        @NonNull HttpServletRequest request,
        @NonNull HttpServletResponse response,
        @NonNull FilterChain chain
    ) throws ServletException, IOException {

        String cabecera = request.getHeader("Authorization");

        System.out.println(
            "JWT DEBUG - Authorization recibido: " + (cabecera != null)
        );

        if (cabecera != null && cabecera.startsWith("Bearer ")) {

            String token = cabecera.substring(7);

            System.out.println(
                "JWT DEBUG - Token presente: " + !token.isBlank()
            );

            boolean tokenValido = jwtService.validarToken(token);

            System.out.println(
                "JWT DEBUG - Token valido: " + tokenValido
            );

            if (tokenValido) {

                String correo = jwtService.extraerCorreo(token);

                System.out.println(
                    "JWT DEBUG - Correo extraido: " + correo
                );

                usuarioRepository.findByCorreo(correo)
                    .filter(usuario -> Boolean.TRUE.equals(usuario.getEstado()))
                    .ifPresent(usuario -> {

                        System.out.println(
                            "JWT DEBUG - Rol encontrado: "
                            + usuario.getRol().getNombre()
                        );

                        String autoridad =
                            "ROLE_" + usuario.getRol().getNombre();

                        var autenticacion =
                            new UsernamePasswordAuthenticationToken(
                                correo,
                                null,
                                List.of(
                                    new SimpleGrantedAuthority(autoridad)
                                )
                            );

                        SecurityContextHolder.getContext()
                            .setAuthentication(autenticacion);

                        System.out.println(
                            "JWT DEBUG - Autenticacion establecida correctamente"
                        );
                    });
            }
        }

        chain.doFilter(request, response);
    }
}
