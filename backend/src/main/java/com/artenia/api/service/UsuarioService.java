
package com.artenia.api.service;

import com.artenia.api.dto.*;
import com.artenia.api.entity.*;
import com.artenia.api.repository.*;
import com.artenia.api.security.JwtService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;
import java.util.Locale;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final BCryptPasswordEncoder encoder;
    private final JwtService jwtService;
    private final ClienteRepository clienteRepository;

    public UsuarioService(
        UsuarioRepository usuarioRepository,
        ClienteRepository clienteRepository,
        RolRepository rolRepository,
        BCryptPasswordEncoder encoder,
        JwtService jwtService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.rolRepository = rolRepository;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public UsuarioResponse registrar(UsuarioRegistroRequest datos) {

        String correo = datos.correo()
            .trim()
            .toLowerCase(Locale.ROOT);

        if (usuarioRepository.existsByCorreo(correo)) {
            throw new IllegalArgumentException(
                "El correo ya está registrado"
            );
        }

        Rol rol = rolRepository.findById(2)
            .orElseThrow(() -> new IllegalStateException(
                "No existe el rol CLIENTE"
            ));

        if (!"CLIENTE".equals(rol.getNombre())) {
            throw new IllegalStateException(
                "Configuración de roles incorrecta"
            );
        }

        Usuario usuario = new Usuario();

        usuario.setRol(rol);
        usuario.setNombres(datos.nombres().trim());
        usuario.setApellidos(datos.apellidos().trim());
        usuario.setCorreo(correo);
        usuario.setPasswordHash(
            encoder.encode(datos.password())
        );

        if (datos.telefono() != null &&
            !datos.telefono().isBlank()) {
            usuario.setTelefono(datos.telefono().trim());
        }

        Usuario usuarioGuardado =
            usuarioRepository.save(usuario);

        Cliente cliente = new Cliente();
        cliente.setUsuario(usuarioGuardado);

        clienteRepository.save(cliente);

        return UsuarioResponse.desde(usuarioGuardado);
    }

    public LoginResponse iniciarSesion(LoginRequest datos) {

        String correo = datos.correo()
            .trim()
            .toLowerCase(Locale.ROOT);

        Usuario usuario = usuarioRepository.findByCorreo(correo)
            .orElseThrow(() -> new IllegalArgumentException(
                "Credenciales incorrectas"
            ));

        if (!Boolean.TRUE.equals(usuario.getEstado()) ||
            !encoder.matches(
                datos.password(),
                usuario.getPasswordHash()
            )) {
            throw new IllegalArgumentException(
                "Credenciales incorrectas"
            );
        }

        String token = jwtService.generarToken(
            usuario.getCorreo(),
            usuario.getRol().getNombre()
        );

        return new LoginResponse(
            token,
            "Bearer",
            UsuarioResponse.desde(usuario)
        );
    }

    public List<UsuarioResponse> listar() {

        return usuarioRepository.findAll()
            .stream()
            .map(UsuarioResponse::desde)
            .toList();
    }
}
