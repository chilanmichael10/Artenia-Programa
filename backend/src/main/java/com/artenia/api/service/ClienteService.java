package com.artenia.api.service;

import com.artenia.api.entity.Cliente;
import com.artenia.api.entity.Usuario;
import com.artenia.api.repository.ClienteRepository;
import com.artenia.api.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository repository;
    private final UsuarioRepository usuarioRepository;

    public ClienteService(
        ClienteRepository repository,
        UsuarioRepository usuarioRepository
    ) {
        this.repository = repository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<Cliente> listar() {
        return repository.findAll();
    }

    public Cliente buscar(Integer id) {
        return repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "Cliente no encontrado"
            ));
    }

    public Cliente buscarPorUsuario(Integer idUsuario) {
        return repository.findByUsuarioIdUsuario(idUsuario)
            .orElseThrow(() -> new IllegalArgumentException(
                "Cliente no encontrado para este usuario"
            ));
    }

    public Cliente guardar(Cliente cliente) {

        if (cliente.getUsuario() == null ||
            cliente.getUsuario().getIdUsuario() == null) {
            throw new IllegalArgumentException(
                "Debe indicar un usuario"
            );
        }

        Integer idUsuario = cliente.getUsuario().getIdUsuario();

        Usuario usuario = usuarioRepository.findById(idUsuario)
            .orElseThrow(() -> new IllegalArgumentException(
                "Usuario no encontrado"
            ));

        if (repository.existsByUsuarioIdUsuario(idUsuario)) {
            throw new IllegalArgumentException(
                "Este usuario ya tiene un perfil de cliente"
            );
        }

        cliente.setUsuario(usuario);

        return repository.save(cliente);
    }

    public Cliente actualizar(Integer id, Cliente datos) {

        Cliente cliente = buscar(id);

        cliente.setFechaNacimiento(datos.getFechaNacimiento());
        cliente.setDireccion(datos.getDireccion());
        cliente.setCiudad(datos.getCiudad());
        cliente.setProvincia(datos.getProvincia());

        return repository.save(cliente);
    }
}
