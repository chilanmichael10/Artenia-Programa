package com.artenia.api.controller;

import com.artenia.api.entity.Cliente;
import com.artenia.api.service.ClienteService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService service;

    public ClienteController(ClienteService service) {
        this.service = service;
    }

    @GetMapping
    public List<Cliente> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Cliente buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @GetMapping("/usuario/{idUsuario}")
    public Cliente buscarPorUsuario(
        @PathVariable Integer idUsuario
    ) {
        return service.buscarPorUsuario(idUsuario);
    }

    @PostMapping
    public Cliente guardar(@RequestBody Cliente cliente) {
        return service.guardar(cliente);
    }

    @PutMapping("/{id}")
    public Cliente actualizar(
        @PathVariable Integer id,
        @RequestBody Cliente cliente
    ) {
        return service.actualizar(id, cliente);
    }
}
