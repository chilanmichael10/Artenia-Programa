package com.artenia.api.service;

import com.artenia.api.entity.Inventario;
import com.artenia.api.entity.MovimientoInventario;
import com.artenia.api.repository.InventarioRepository;
import com.artenia.api.repository.MovimientoInventarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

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
        return repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "Movimiento no encontrado"
            ));
    }

    public List<MovimientoInventario> listarPorInventario(Integer id) {
        return repository.findByInventarioIdInventario(id);
    }

    @Transactional
    public MovimientoInventario registrar(MovimientoInventario movimiento) {

        if (movimiento.getInventario() == null ||
            movimiento.getInventario().getIdInventario() == null) {
            throw new IllegalArgumentException("Debe indicar el inventario");
        }

        if (movimiento.getCantidad() == null ||
            movimiento.getCantidad() <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }

        if (movimiento.getTipoMovimiento() == null) {
            throw new IllegalArgumentException("Debe indicar el tipo de movimiento");
        }

        String tipo = movimiento.getTipoMovimiento().toUpperCase();

        if (!tipo.equals("ENTRADA") &&
            !tipo.equals("SALIDA") &&
            !tipo.equals("AJUSTE")) {
            throw new IllegalArgumentException("Tipo de movimiento no válido");
        }

        Inventario inventario = inventarioRepository.findById(
            movimiento.getInventario().getIdInventario()
        ).orElseThrow(() -> new IllegalArgumentException(
            "Inventario no encontrado"
        ));

        int stock = inventario.getStockActual();
        int cantidad = movimiento.getCantidad();

        switch (tipo) {
            case "ENTRADA":
                stock += cantidad;
                break;

            case "SALIDA":
                if (cantidad > stock) {
                    throw new IllegalArgumentException(
                        "Stock insuficiente para realizar la salida"
                    );
                }
                stock -= cantidad;
                break;

            case "AJUSTE":
                stock = cantidad;
                break;
        }

        inventario.setStockActual(stock);
        inventarioRepository.save(inventario);

        movimiento.setInventario(inventario);
        movimiento.setTipoMovimiento(tipo);

        return repository.save(movimiento);
    }
}
