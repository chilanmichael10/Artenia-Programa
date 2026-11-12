package com.artenia.api.controller;

import com.artenia.api.entity.MovimientoInventario;
import com.artenia.api.service.MovimientoInventarioService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/movimientos-inventario")
public class MovimientoInventarioController {

    private final MovimientoInventarioService service;

    public MovimientoInventarioController(
        MovimientoInventarioService service
    ) {
        this.service = service;
    }

    @GetMapping
    public List<MovimientoInventario> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public MovimientoInventario buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @GetMapping("/inventario/{id}")
    public List<MovimientoInventario> listarPorInventario(
        @PathVariable Integer id
    ) {
        return service.listarPorInventario(id);
    }

    @PostMapping
    public MovimientoInventario registrar(
        @RequestBody MovimientoInventario movimiento
    ) {
        return service.registrar(movimiento);
    }
}
