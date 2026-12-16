package com.artenia.api.service;

import com.artenia.api.entity.Temporada;
import com.artenia.api.repository.TemporadaRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Objects;

@Service
public class TemporadaService {

    private final TemporadaRepository repository;

    private static final List<String> TIPOS = List.of(
        "TURISTICA", "COMERCIAL", "FESTIVA", "REGULAR"
    );

    private static final List<String> DEMANDAS = List.of(
        "ALTA", "MEDIA", "BAJA"
    );

    public TemporadaService(TemporadaRepository repository) {
        this.repository = repository;
    }

    public List<Temporada> listar() {
        return repository.findAll();
    }

    public List<Temporada> listarActivas() {
        return repository.findByEstadoTrue();
    }

    public Temporada buscar(Integer id) {

    Objects.requireNonNull(
        id,
        "El ID de la temporada es obligatorio"
    );

    return repository.findById(id)
        .orElseThrow(() -> new IllegalArgumentException(
            "Temporada no encontrada"
        ));
    }

    public List<Temporada> listarPorTipo(String tipo) {
        validarTipo(tipo);
        return repository.findByTipoTemporada(tipo.toUpperCase());
    }

    public List<Temporada> listarPorDemanda(String demanda) {
        validarDemanda(demanda);
        return repository.findByNivelDemanda(demanda.toUpperCase());
    }

    public Temporada guardar(Temporada temporada) {
        validarDatos(temporada);

        temporada.setTipoTemporada(
            temporada.getTipoTemporada().toUpperCase()
        );

        temporada.setNivelDemanda(
            temporada.getNivelDemanda().toUpperCase()
        );

        if (temporada.getEstado() == null) {
            temporada.setEstado(true);
        }

        return repository.save(temporada);
    }

    public Temporada actualizar(Integer id, Temporada datos) {
        Temporada temporada = buscar(id);

        validarDatos(datos);

        temporada.setNombre(datos.getNombre());
        temporada.setTipoTemporada(datos.getTipoTemporada().toUpperCase());
        temporada.setNivelDemanda(datos.getNivelDemanda().toUpperCase());
        temporada.setFechaInicio(datos.getFechaInicio());
        temporada.setFechaFin(datos.getFechaFin());
        temporada.setDescripcion(datos.getDescripcion());

        return repository.save(temporada);
    }

    public Temporada cambiarEstado(Integer id, Boolean estado) {
        if (estado == null) {
            throw new IllegalArgumentException("Debe indicar el estado");
        }

        Temporada temporada = buscar(id);
        temporada.setEstado(estado);

        return repository.save(temporada);
    }

    private void validarDatos(Temporada temporada) {
        if (temporada.getNombre() == null ||
            temporada.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }

        validarTipo(temporada.getTipoTemporada());
        validarDemanda(temporada.getNivelDemanda());

        if (temporada.getFechaInicio() == null ||
            temporada.getFechaFin() == null ||
            temporada.getFechaFin().isBefore(temporada.getFechaInicio())) {
            throw new IllegalArgumentException("Las fechas no son válidas");
        }
    }

    private void validarTipo(String tipo) {
        if (tipo == null || !TIPOS.contains(tipo.toUpperCase())) {
            throw new IllegalArgumentException("Tipo de temporada no válido");
        }
    }

    private void validarDemanda(String demanda) {
        if (demanda == null || !DEMANDAS.contains(demanda.toUpperCase())) {
            throw new IllegalArgumentException("Nivel de demanda no válido");
        }
    }
}
