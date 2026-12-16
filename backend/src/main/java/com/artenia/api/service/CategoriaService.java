
package com.artenia.api.service;

import com.artenia.api.entity.Categoria;
import com.artenia.api.repository.CategoriaRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class CategoriaService {

    private final CategoriaRepository repository;

    public CategoriaService(CategoriaRepository repository) {
        this.repository = repository;
    }

    public List<Categoria> listar() {
        return repository.findAll();
    }

    public Categoria buscar(Integer id) {

        Objects.requireNonNull(
            id,
            "El ID de la categoría es obligatorio"
        );

        return repository.findById(id)
            .orElseThrow(() ->
                new IllegalArgumentException("Categoría no encontrada")
            );
    }

    public Categoria guardar(Categoria categoria) {

        Objects.requireNonNull(
            categoria,
            "Los datos de la categoría son obligatorios"
        );

        validarNombre(categoria.getNombre(), null);

        categoria.setNombre(categoria.getNombre().trim());

        if (categoria.getEstado() == null) {
            categoria.setEstado(true);
        }

        return repository.save(categoria);
    }

    public Categoria actualizar(Integer id, Categoria datos) {

        Objects.requireNonNull(
            datos,
            "Los datos de actualización son obligatorios"
        );

        Categoria categoria = buscar(id);

        validarNombre(datos.getNombre(), id);

        categoria.setNombre(datos.getNombre().trim());
        categoria.setDescripcion(datos.getDescripcion());

        return repository.save(categoria);
    }

    public Categoria cambiarEstado(Integer id, boolean activo) {

        Categoria categoria = buscar(id);

        categoria.setEstado(activo);

        return repository.save(categoria);
    }

    public void eliminar(Integer id) {
        cambiarEstado(id, false);
    }

    private void validarNombre(String nombre, Integer idExcluir) {

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                "El nombre de la categoría es obligatorio"
            );
        }

        boolean duplicada = repository.findAll().stream()
            .anyMatch(categoria ->
                !Objects.equals(categoria.getIdCategoria(), idExcluir)
                && categoria.getNombre().equalsIgnoreCase(nombre.trim())
            );

        if (duplicada) {
            throw new IllegalArgumentException(
                "Ya existe una categoría con ese nombre"
            );
        }
    }
}
