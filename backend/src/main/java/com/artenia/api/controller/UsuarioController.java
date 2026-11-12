package com.artenia.api.controller;

import com.artenia.api.dto.*;
import com.artenia.api.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registrar(
        @Valid @RequestBody UsuarioRegistroRequest datos
    ) {
        return usuarioService.registrar(datos);
    }

    @PostMapping("/login")
    public LoginResponse iniciarSesion(
        @Valid @RequestBody LoginRequest datos
    ) {
        return usuarioService.iniciarSesion(datos);
    }

    @GetMapping
    public List<UsuarioResponse> listar() {
        return usuarioService.listar();
    }
}