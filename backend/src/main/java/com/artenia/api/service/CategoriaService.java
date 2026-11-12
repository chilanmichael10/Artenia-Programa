package com.artenia.api.service;

import com.artenia.api.entity.Categoria;
import com.artenia.api.repository.CategoriaRepository;
import org.springframework.stereotype.Service;
import java.util.List;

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
        return repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada"));
    }

    public Categoria guardar(Categoria categoria) {
        return repository.save(categoria);
    }

    public void eliminar(Integer id) {
        Categoria categoria = buscar(id);
        categoria.setEstado(false);
        repository.save(categoria);
    }
}