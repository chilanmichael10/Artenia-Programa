package com.artenia.api.controller;

import com.artenia.api.entity.TemporadaPuntoComercial;
import com.artenia.api.service.TemporadaPuntoComercialService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/temporadas-puntos")
public class TemporadaPuntoComercialController {

    private final TemporadaPuntoComercialService service;

    public TemporadaPuntoComercialController(
        TemporadaPuntoComercialService service
    ) {
        this.service = service;
    }

    @GetMapping
    public List<TemporadaPuntoComercial> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public TemporadaPuntoComercial buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @GetMapping("/temporada/{id}")
    public List<TemporadaPuntoComercial> listarPorTemporada(
        @PathVariable Integer id
    ) {
        return service.listarPorTemporada(id);
    }

    @GetMapping("/punto/{id}")
    public List<TemporadaPuntoComercial> listarPorPunto(
        @PathVariable Integer id
    ) {
        return service.listarPorPunto(id);
    }

    @PostMapping
    public TemporadaPuntoComercial guardar(
        @RequestBody TemporadaPuntoComercial asociacion
    ) {
        return service.guardar(asociacion);
    }

    @PutMapping("/{id}")
    public TemporadaPuntoComercial actualizar(
        @PathVariable Integer id,
        @RequestBody TemporadaPuntoComercial datos
    ) {
        return service.actualizar(id, datos);
    }

    @PatchMapping("/{id}/estado")
    public TemporadaPuntoComercial cambiarEstado(
        @PathVariable Integer id,
        @RequestParam Boolean estado
    ) {
        return service.cambiarEstado(id, estado);
    }
}
