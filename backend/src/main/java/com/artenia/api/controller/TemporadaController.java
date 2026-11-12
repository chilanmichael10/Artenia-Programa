package com.artenia.api.controller;

import com.artenia.api.entity.Temporada;
import com.artenia.api.service.TemporadaService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/temporadas")
public class TemporadaController {

    private final TemporadaService service;

    public TemporadaController(TemporadaService service) {
        this.service = service;
    }

    @GetMapping
    public List<Temporada> listar() {
        return service.listar();
    }

    @GetMapping("/activas")
    public List<Temporada> listarActivas() {
        return service.listarActivas();
    }

    @GetMapping("/{id}")
    public Temporada buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @GetMapping("/tipo/{tipo}")
    public List<Temporada> listarPorTipo(@PathVariable String tipo) {
        return service.listarPorTipo(tipo);
    }

    @GetMapping("/demanda/{demanda}")
    public List<Temporada> listarPorDemanda(
        @PathVariable String demanda
    ) {
        return service.listarPorDemanda(demanda);
    }

    @PostMapping
    public Temporada guardar(@RequestBody Temporada temporada) {
        return service.guardar(temporada);
    }

    @PutMapping("/{id}")
    public Temporada actualizar(
        @PathVariable Integer id,
        @RequestBody Temporada temporada
    ) {
        return service.actualizar(id, temporada);
    }

    @PatchMapping("/{id}/estado")
    public Temporada cambiarEstado(
        @PathVariable Integer id,
        @RequestParam Boolean estado
    ) {
        return service.cambiarEstado(id, estado);
    }
}
