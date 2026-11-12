package com.artenia.api.controller;

import com.artenia.api.entity.PuntoComercial;
import com.artenia.api.service.PuntoComercialService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/puntos-comerciales")
public class PuntoComercialController {

    private final PuntoComercialService service;

    public PuntoComercialController(PuntoComercialService service) {
        this.service = service;
    }

    @GetMapping
    public List<PuntoComercial> listar() {
        return service.listar();
    }

    @GetMapping("/activos")
    public List<PuntoComercial> listarActivos() {
        return service.listarActivos();
    }

    @GetMapping("/{id}")
    public PuntoComercial buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @GetMapping("/tipo/{tipo}")
    public List<PuntoComercial> listarPorTipo(
        @PathVariable String tipo
    ) {
        return service.listarPorTipo(tipo);
    }

    @PostMapping
    public PuntoComercial guardar(@RequestBody PuntoComercial punto) {
        return service.guardar(punto);
    }

    @PutMapping("/{id}")
    public PuntoComercial actualizar(
        @PathVariable Integer id,
        @RequestBody PuntoComercial punto
    ) {
        return service.actualizar(id, punto);
    }

    @PatchMapping("/{id}/estado")
    public PuntoComercial cambiarEstado(
        @PathVariable Integer id,
        @RequestParam Boolean estado
    ) {
        return service.cambiarEstado(id, estado);
    }
}
