package com.artenia.api.controller;

import com.artenia.api.entity.Inventario;
import com.artenia.api.service.InventarioService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/inventario")
public class InventarioController {

    private final InventarioService service;

    public InventarioController(InventarioService service) {
        this.service = service;
    }

    @GetMapping
    public List<Inventario> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Inventario buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @PostMapping
    public Inventario guardar(@RequestBody Inventario inventario) {
        return service.guardar(inventario);
    }

    @PutMapping("/{id}")
    public Inventario actualizar(
        @PathVariable Integer id,
        @RequestBody Inventario inventario
    ) {
        return service.actualizar(id, inventario);
    }
}
