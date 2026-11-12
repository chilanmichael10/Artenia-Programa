package com.artenia.api.service;

import com.artenia.api.entity.Inventario;
import com.artenia.api.entity.Producto;
import com.artenia.api.repository.InventarioRepository;
import com.artenia.api.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import java.util.List;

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
        return repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "Inventario no encontrado"
            ));
    }

    public Inventario guardar(Inventario inventario) {

        if (inventario.getStockActual() == null ||
            inventario.getStockActual() < 0) {
            throw new IllegalArgumentException("Stock actual no válido");
        }

        if (inventario.getStockMinimo() == null ||
            inventario.getStockMinimo() < 0) {
            throw new IllegalArgumentException("Stock mínimo no válido");
        }

        if (inventario.getProducto() == null ||
            inventario.getProducto().getIdProducto() == null) {
            throw new IllegalArgumentException("Debe indicar un producto");
        }

        Integer idProducto = inventario.getProducto().getIdProducto();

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
        return repository.save(inventario);
    }

    public Inventario actualizar(Integer id, Inventario datos) {
        Inventario inventario = buscar(id);

        if (datos.getStockActual() == null || datos.getStockActual() < 0 ||
            datos.getStockMinimo() == null || datos.getStockMinimo() < 0) {
            throw new IllegalArgumentException("Las cantidades no son válidas");
        }

        inventario.setStockActual(datos.getStockActual());
        inventario.setStockMinimo(datos.getStockMinimo());
        inventario.setUbicacion(datos.getUbicacion());

        return repository.save(inventario);
    }
}
