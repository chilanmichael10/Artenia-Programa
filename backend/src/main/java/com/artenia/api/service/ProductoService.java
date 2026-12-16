
package com.artenia.api.service;

import com.artenia.api.entity.Categoria;
import com.artenia.api.entity.Producto;
import com.artenia.api.repository.CategoriaRepository;
import com.artenia.api.repository.ProductoRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class ProductoService {

    private final ProductoRepository repository;
    private final CategoriaRepository categoriaRepository;

    public ProductoService(
        ProductoRepository repository,
        CategoriaRepository categoriaRepository
    ) {
        this.repository = repository;
        this.categoriaRepository = categoriaRepository;
    }

    public List<Producto> listar() {
        return repository.findByEstadoTrue();
    }

    public Producto buscar(Integer id) {

        Objects.requireNonNull(
            id,
            "El ID del producto es obligatorio"
        );

        return repository.findById(id)
            .filter(producto -> Boolean.TRUE.equals(producto.getEstado()))
            .orElseThrow(() -> new IllegalArgumentException(
                "Producto no encontrado"
            ));
    }

    public Producto guardar(Producto producto) {

        Objects.requireNonNull(
            producto,
            "Los datos del producto son obligatorios"
        );

        if (producto.getNombre() == null ||
            producto.getNombre().isBlank()) {
            throw new IllegalArgumentException(
                "El nombre es obligatorio"
            );
        }

        if (producto.getPrecio() == null ||
            producto.getPrecio().signum() < 0) {
            throw new IllegalArgumentException("Precio no válido");
        }

        if (producto.getCosto() != null &&
            producto.getCosto().signum() < 0) {
            throw new IllegalArgumentException("Costo no válido");
        }

        if (producto.getCategoria() != null &&
            producto.getCategoria().getIdCategoria() != null) {

            Integer idCategoria = Objects.requireNonNull(
                producto.getCategoria().getIdCategoria()
            );

            Categoria categoria = categoriaRepository
                .findById(idCategoria)
                .orElseThrow(() -> new IllegalArgumentException(
                    "Categoría no encontrada"
                ));

            producto.setCategoria(categoria);

        } else {
            producto.setCategoria(null);
        }

        if (producto.getEstado() == null) {
            producto.setEstado(true);
        }

        return repository.save(producto);
    }

    public Producto actualizar(Integer id, Producto datos) {

        Objects.requireNonNull(
            datos,
            "Los datos de actualización son obligatorios"
        );

        Producto producto = buscar(id);

        producto.setNombre(datos.getNombre());
        producto.setDescripcion(datos.getDescripcion());
        producto.setPrecio(datos.getPrecio());
        producto.setCosto(datos.getCosto());
        producto.setImagenUrl(datos.getImagenUrl());
        producto.setCategoria(datos.getCategoria());

        return guardar(producto);
    }

    public void eliminar(Integer id) {

        Producto producto = buscar(id);
        producto.setEstado(false);

        repository.save(producto);
    }
}
