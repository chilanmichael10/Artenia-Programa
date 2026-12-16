
package com.artenia.api.service;

import com.artenia.api.entity.Inventario;
import com.artenia.api.entity.Producto;
import com.artenia.api.repository.InventarioRepository;
import com.artenia.api.repository.ProductoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class InventarioService {

    private final InventarioRepository repository;
    private final ProductoRepository productoRepository;

    public InventarioService(
        InventarioRepository repository,
        ProductoRepository productoRepository
    ) {
        this.repository = repository;
        this.productoRepository = productoRepository;
    }

    public List<Inventario> listar() {
        return repository.findAll();
    }

    public Inventario buscar(Integer id) {

        Objects.requireNonNull(
            id,
            "El ID del inventario es obligatorio"
        );

        return repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "Inventario no encontrado"
            ));
    }

    @Transactional
    public Inventario guardar(Inventario inventario) {

        if (inventario == null) {
            throw new IllegalArgumentException(
                "Debe proporcionar los datos del inventario"
            );
        }

        if (inventario.getStockActual() != null &&
            inventario.getStockActual() != 0) {
            throw new IllegalArgumentException(
                "El inventario debe crearse con stock cero. " +
                "Registre las existencias mediante un movimiento de entrada."
            );
        }

        if (inventario.getStockMinimo() == null ||
            inventario.getStockMinimo() < 0) {
            throw new IllegalArgumentException(
                "El stock mínimo no puede ser negativo"
            );
        }

        if (inventario.getProducto() == null ||
            inventario.getProducto().getIdProducto() == null) {
            throw new IllegalArgumentException(
                "Debe indicar un producto"
            );
        }

        Integer idProducto = Objects.requireNonNull(
            inventario.getProducto().getIdProducto()
        );

        Producto producto = productoRepository.findById(idProducto)
            .orElseThrow(() -> new IllegalArgumentException(
                "Producto no encontrado"
            ));

        if (repository.findByProductoIdProducto(idProducto).isPresent()) {
            throw new IllegalArgumentException(
                "El producto ya tiene un registro de inventario"
            );
        }

        inventario.setProducto(producto);
        inventario.setStockActual(0);

        return repository.save(inventario);
    }

    @Transactional
    public Inventario actualizar(Integer id, Inventario datos) {

        if (datos == null) {
            throw new IllegalArgumentException(
                "Debe proporcionar los datos del inventario"
            );
        }

        Objects.requireNonNull(
            id,
            "El ID del inventario es obligatorio"
        );

        Inventario inventario = repository
            .buscarPorIdConBloqueo(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "Inventario no encontrado"
            ));

        if (datos.getStockMinimo() == null ||
            datos.getStockMinimo() < 0) {
            throw new IllegalArgumentException(
                "El stock mínimo no puede ser negativo"
            );
        }

        inventario.setStockMinimo(datos.getStockMinimo());
        inventario.setUbicacion(datos.getUbicacion());

        return repository.save(inventario);
    }
}
