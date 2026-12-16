
package com.artenia.api.controller;

import com.artenia.api.entity.Categoria;
import com.artenia.api.service.CategoriaService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaService service;

    public CategoriaController(CategoriaService service) {
        this.service = service;
    }

    @GetMapping
    public List<Categoria> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Categoria buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @PostMapping
    public Categoria guardar(@RequestBody Categoria categoria) {
        return service.guardar(categoria);
    }

    @PutMapping("/{id}")
    public Categoria actualizar(
        @PathVariable Integer id,
        @RequestBody Categoria categoria
    ) {
        return service.actualizar(id, categoria);
    }

    @PutMapping("/{id}/estado")
    public Categoria cambiarEstado(
        @PathVariable Integer id,
        @RequestParam boolean activo
    ) {
        return service.cambiarEstado(id, activo);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Integer id) {
        service.eliminar(id);
    }
}
