package com.artenia.api.service;

import com.artenia.api.entity.RecuperacionContrasena;
import com.artenia.api.entity.Usuario;
import com.artenia.api.repository.RecuperacionContrasenaRepository;
import com.artenia.api.repository.UsuarioRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class RecuperacionContrasenaService {

    private final RecuperacionContrasenaRepository recuperacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final JavaMailSender mailSender;
    private final BCryptPasswordEncoder encoder;
    private final SecureRandom random = new SecureRandom();

    @Value("${spring.mail.username}")
    private String correoEmisor;

    @Value("${artenia.frontend.url:http://localhost:4200}")
    private String frontendUrl;

    public RecuperacionContrasenaService(
        RecuperacionContrasenaRepository recuperacionRepository,
        UsuarioRepository usuarioRepository,
        JavaMailSender mailSender,
        BCryptPasswordEncoder encoder
    ) {
        this.recuperacionRepository = recuperacionRepository;
        this.usuarioRepository = usuarioRepository;
        this.mailSender = mailSender;
        this.encoder = encoder;
    }

    @Transactional
    public void solicitar(String correo) {

        usuarioRepository.findByCorreo(correo.trim().toLowerCase())
            .filter(usuario -> Boolean.TRUE.equals(usuario.getEstado()))
            .ifPresent(usuario -> enviarEnlace(usuario));
    }

    private void enviarEnlace(Usuario usuario) {

        recuperacionRepository.deleteByUsuarioIdUsuario(
            usuario.getIdUsuario()
        );

        byte[] bytes = new byte[32];
        random.nextBytes(bytes);

        String token = Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(bytes);

        RecuperacionContrasena recuperacion =
            new RecuperacionContrasena();

        recuperacion.setUsuario(usuario);
        recuperacion.setTokenHash(calcularHash(token));
        recuperacion.setFechaExpiracion(
            LocalDateTime.now().plusMinutes(15)
        );
        recuperacion.setUsado(false);

        recuperacionRepository.save(recuperacion);

        String enlace = frontendUrl
            + "/restablecer-contrasena?token=" + token;

        SimpleMailMessage mensaje = new SimpleMailMessage();

        mensaje.setFrom(correoEmisor);
        mensaje.setTo(usuario.getCorreo());
        mensaje.setSubject("Recuperación de contraseña - ARTENIA");

        mensaje.setText(
            "Hola " + usuario.getNombres() + ",\n\n"
            + "Recibimos una solicitud para restablecer tu contraseña "
            + "de ARTENIA.\n\n"
            + "Para crear una contraseña nueva, ingresa al siguiente enlace:\n"
            + enlace + "\n\n"
            + "Este enlace vence en 15 minutos y solo puede utilizarse una vez.\n"
            + "Si no solicitaste este cambio, ignora este mensaje.\n\n"
            + "Equipo ARTENIA"
        );

        mailSender.send(mensaje);
    }

    @Transactional
    public void restablecer(String token, String nuevaPassword) {

        if (token == null || token.isBlank()
            || nuevaPassword == null
            || nuevaPassword.length() < 8
            || nuevaPassword.length() > 72) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Datos de recuperación inválidos"
            );
        }

        String hash = calcularHash(token);

        RecuperacionContrasena recuperacion =
            recuperacionRepository.findByTokenHash(hash)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Enlace inválido o vencido"
                ));

        if (Boolean.TRUE.equals(recuperacion.getUsado())
            || !recuperacion.getFechaExpiracion().isAfter(
                LocalDateTime.now()
            )) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Enlace inválido o vencido"
            );
        }

        Usuario usuario = recuperacion.getUsuario();

        usuario.setPasswordHash(encoder.encode(nuevaPassword));
        usuarioRepository.save(usuario);

        recuperacion.setUsado(true);
        recuperacionRepository.save(recuperacion);
    }

    private String calcularHash(String valor) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] resultado = digest.digest(
                valor.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(resultado);

        } catch (Exception e) {
            throw new IllegalStateException(
                "No se pudo procesar el token de recuperación",
                e
            );
        }
    }
}
