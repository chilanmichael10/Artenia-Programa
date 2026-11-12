package com.artenia.api.service;

import com.artenia.api.dto.*;
import com.artenia.api.entity.*;
import com.artenia.api.repository.*;
import com.artenia.api.security.JwtService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final BCryptPasswordEncoder encoder;
    private final JwtService jwtService;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          RolRepository rolRepository,
                          BCryptPasswordEncoder encoder,
                          JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public UsuarioResponse registrar(UsuarioRegistroRequest datos) {

        if (usuarioRepository.existsByCorreo(datos.correo())) {
            throw new IllegalArgumentException("El correo ya estÃ¡ registrado");
        }

        Rol rol = rolRepository.findById(2)
            .orElseThrow(() -> new IllegalArgumentException("No existe el rol CLIENTE"));

        if (!"CLIENTE".equals(rol.getNombre())) {
            throw new IllegalStateException("ConfiguraciÃ³n de roles incorrecta");
        }

        Usuario usuario = new Usuario();
        usuario.setRol(rol);
        usuario.setNombres(datos.nombres());
        usuario.setApellidos(datos.apellidos());
        usuario.setCorreo(datos.correo());
        usuario.setPasswordHash(encoder.encode(datos.password()));
        usuario.setTelefono(datos.telefono());

        return UsuarioResponse.desde(usuarioRepository.save(usuario));
    }

    public LoginResponse iniciarSesion(LoginRequest datos) {

        Usuario usuario = usuarioRepository.findByCorreo(datos.correo())
            .orElseThrow(() -> new IllegalArgumentException("Credenciales incorrectas"));

        if (!Boolean.TRUE.equals(usuario.getEstado()) ||
            !encoder.matches(datos.password(), usuario.getPasswordHash())) {
            throw new IllegalArgumentException("Credenciales incorrectas");
        }

        String token = jwtService.generarToken(
            usuario.getCorreo(),
            usuario.getRol().getNombre()
        );

        return new LoginResponse(token, "Bearer", UsuarioResponse.desde(usuario));
    }

    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll()
            .stream()
            .map(UsuarioResponse::desde)
            .toList();
    }
}