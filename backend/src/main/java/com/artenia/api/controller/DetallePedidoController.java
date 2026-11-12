package com.artenia.api.controller;

import com.artenia.api.entity.DetallePedido;
import com.artenia.api.service.DetallePedidoService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/detalles-pedido")
public class DetallePedidoController {

    private final DetallePedidoService service;

    public DetallePedidoController(DetallePedidoService service) {
        this.service = service;
    }

    @GetMapping
    public List<DetallePedido> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public DetallePedido buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @GetMapping("/pedido/{idPedido}")
    public List<DetallePedido> listarPorPedido(
        @PathVariable Integer idPedido
    ) {
        return service.listarPorPedido(idPedido);
    }

    @PostMapping
    public DetallePedido guardar(@RequestBody DetallePedido detalle) {
        return service.guardar(detalle);
    }

    @PutMapping("/{id}")
    public DetallePedido actualizar(
        @PathVariable Integer id,
        @RequestBody DetallePedido detalle
    ) {
        return service.actualizar(id, detalle);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Integer id) {
        service.eliminar(id);
    }
}
