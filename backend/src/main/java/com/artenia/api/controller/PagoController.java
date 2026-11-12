package com.artenia.api.controller;

import com.artenia.api.entity.Pago;
import com.artenia.api.service.PagoService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/pagos")
public class PagoController {

    private final PagoService service;

    public PagoController(PagoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Pago> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Pago buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @GetMapping("/pedido/{idPedido}")
    public List<Pago> listarPorPedido(
        @PathVariable Integer idPedido
    ) {
        return service.listarPorPedido(idPedido);
    }

    @PostMapping
    public Pago guardar(@RequestBody Pago pago) {
        return service.guardar(pago);
    }
}
