package com.artenia.api.controller;

import com.artenia.api.service.CarritoService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/carrito")
@PreAuthorize("hasRole('CLIENTE')")
public class CarritoController {

    private final CarritoService carritoService;

    public CarritoController(CarritoService carritoService) {
        this.carritoService = carritoService;
    }

    public record ProductoCarritoRequest(
        Integer idProducto,
        Integer cantidad
    ) {}

    private void validar(ProductoCarritoRequest datos) {
        if (datos == null
            || datos.idProducto() == null
            || datos.cantidad() == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debe indicar producto y cantidad"
            );
        }
    }

    @GetMapping
    public Map<String, Object> consultar() {
        return carritoService.consultar();
    }

    @PostMapping("/agregar")
    public Map<String, Object> agregar(
        @RequestBody ProductoCarritoRequest datos
    ) {
        validar(datos);
        return carritoService.agregar(
            datos.idProducto(),
            datos.cantidad()
        );
    }

    @PutMapping("/cantidad")
    public Map<String, Object> cambiarCantidad(
        @RequestBody ProductoCarritoRequest datos
    ) {
        validar(datos);
        return carritoService.cambiarCantidad(
            datos.idProducto(),
            datos.cantidad()
        );
    }

    @DeleteMapping("/productos/{idProducto}")
    public Map<String, Object> eliminar(
        @PathVariable Integer idProducto
    ) {
        return carritoService.eliminar(idProducto);
    }
}
