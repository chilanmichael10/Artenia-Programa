package com.artenia.api.controller;

import com.artenia.api.service.RecuperacionContrasenaService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios")
public class RecuperacionContrasenaController {

    private final RecuperacionContrasenaService service;

    public RecuperacionContrasenaController(
        RecuperacionContrasenaService service
    ) {
        this.service = service;
    }

    public record SolicitudRecuperacion(
        @NotBlank @Email String correo
    ) {}

    public record RestablecerRequest(
        @NotBlank String token,
        @NotBlank @Size(min = 8, max = 72) String nuevaPassword
    ) {}

    @PostMapping("/recuperar-contrasena")
    @ResponseStatus(HttpStatus.OK)
    public MensajeResponse recuperar(
        @Valid @RequestBody SolicitudRecuperacion datos
    ) {
        service.solicitar(datos.correo());

        return new MensajeResponse(
            "Si el correo está registrado, recibirás un enlace de recuperación."
        );
    }

    @PostMapping("/restablecer-contrasena")
    @ResponseStatus(HttpStatus.OK)
    public MensajeResponse restablecer(
        @Valid @RequestBody RestablecerRequest datos
    ) {
        service.restablecer(
            datos.token(),
            datos.nuevaPassword()
        );

        return new MensajeResponse(
            "Contraseña actualizada correctamente."
        );
    }

    public record MensajeResponse(String mensaje) {}
}
