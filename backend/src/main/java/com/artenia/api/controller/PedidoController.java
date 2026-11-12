package com.artenia.api.controller;

import com.artenia.api.entity.Pedido;
import com.artenia.api.service.PedidoService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService service;

    public PedidoController(PedidoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Pedido> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Pedido buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @GetMapping("/cliente/{idCliente}")
    public List<Pedido> listarPorCliente(
        @PathVariable Integer idCliente
    ) {
        return service.listarPorCliente(idCliente);
    }

    @PostMapping
    public Pedido guardar(@RequestBody Pedido pedido) {
        return service.guardar(pedido);
    }

    @PatchMapping("/{id}/estado")
    public Pedido cambiarEstado(
        @PathVariable Integer id,
        @RequestParam String estado
    ) {
        return service.cambiarEstado(id, estado);
    }
}
