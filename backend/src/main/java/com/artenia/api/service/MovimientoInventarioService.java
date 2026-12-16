
package com.artenia.api.service;

import com.artenia.api.entity.Inventario;
import com.artenia.api.entity.MovimientoInventario;
import com.artenia.api.repository.InventarioRepository;
import com.artenia.api.repository.MovimientoInventarioRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
public class MovimientoInventarioService {

    private final MovimientoInventarioRepository repository;
    private final InventarioRepository inventarioRepository;

    public MovimientoInventarioService(
        MovimientoInventarioRepository repository,
        InventarioRepository inventarioRepository
    ) {
        this.repository = repository;
        this.inventarioRepository = inventarioRepository;
    }

    public List<MovimientoInventario> listar() {
        return repository.findAll();
    }

    public MovimientoInventario buscar(Integer id) {

    Objects.requireNonNull(
        id,
        "El ID del movimiento es obligatorio"
    );

    return repository.findById(id)
        .orElseThrow(() -> new IllegalArgumentException(
            "Movimiento no encontrado"
        ));
    }

    public List<MovimientoInventario> listarPorInventario(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException(
                "Debe indicar el inventario"
            );
        }

        return repository.findByInventarioIdInventario(id);
    }

    @Transactional
    public MovimientoInventario registrar(
        MovimientoInventario movimiento
    ) {

        if (movimiento == null) {
            throw new IllegalArgumentException(
                "Debe proporcionar los datos del movimiento"
            );
        }

        if (movimiento.getInventario() == null ||
            movimiento.getInventario().getIdInventario() == null) {
            throw new IllegalArgumentException(
                "Debe indicar el inventario"
            );
        }

        if (movimiento.getCantidad() == null ||
            movimiento.getCantidad() <= 0) {
            throw new IllegalArgumentException(
                "La cantidad debe ser mayor que cero"
            );
        }

        if (movimiento.getTipoMovimiento() == null ||
            movimiento.getTipoMovimiento().isBlank()) {
            throw new IllegalArgumentException(
                "Debe indicar el tipo de movimiento"
            );
        }

        String tipo = movimiento.getTipoMovimiento()
            .trim()
            .toUpperCase(Locale.ROOT);

        if (!tipo.equals("ENTRADA") &&
            !tipo.equals("SALIDA") &&
            !tipo.equals("AJUSTE")) {
            throw new IllegalArgumentException(
                "Tipo de movimiento no válido"
            );
        }

        Integer idInventario =
            movimiento.getInventario().getIdInventario();

        Inventario inventario = inventarioRepository
            .buscarPorIdConBloqueo(idInventario)
            .orElseThrow(() -> new IllegalArgumentException(
                "Inventario no encontrado"
            ));

        Integer stockActual = inventario.getStockActual();

        if (stockActual == null || stockActual < 0) {
            throw new IllegalStateException(
                "El stock actual del inventario no es válido"
            );
        }

        int cantidad = movimiento.getCantidad();
        int nuevoStock;

        switch (tipo) {

            case "ENTRADA":
                nuevoStock = Math.addExact(stockActual, cantidad);
                break;

            case "SALIDA":
                if (cantidad > stockActual) {
                    throw new IllegalArgumentException(
                        "Stock insuficiente para realizar la salida"
                    );
                }

                nuevoStock = stockActual - cantidad;
                break;

            case "AJUSTE":
                // La cantidad representa el stock físico final.
                nuevoStock = cantidad;
                break;

            default:
                throw new IllegalArgumentException(
                    "Tipo de movimiento no válido"
                );
        }

        inventario.setStockActual(nuevoStock);

        inventarioRepository.save(inventario);

        movimiento.setInventario(inventario);
        movimiento.setTipoMovimiento(tipo);

        return repository.save(movimiento);
    }
}
