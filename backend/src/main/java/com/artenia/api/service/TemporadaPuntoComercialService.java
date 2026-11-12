package com.artenia.api.service;

import com.artenia.api.entity.Temporada;
import com.artenia.api.entity.PuntoComercial;
import com.artenia.api.entity.TemporadaPuntoComercial;
import com.artenia.api.repository.TemporadaPuntoComercialRepository;
import com.artenia.api.repository.TemporadaRepository;
import com.artenia.api.repository.PuntoComercialRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;

@Service
public class TemporadaPuntoComercialService {

    private final TemporadaPuntoComercialRepository repository;
    private final TemporadaRepository temporadaRepository;
    private final PuntoComercialRepository puntoRepository;

    public TemporadaPuntoComercialService(
        TemporadaPuntoComercialRepository repository,
        TemporadaRepository temporadaRepository,
        PuntoComercialRepository puntoRepository
    ) {
        this.repository = repository;
        this.temporadaRepository = temporadaRepository;
        this.puntoRepository = puntoRepository;
    }

    public List<TemporadaPuntoComercial> listar() {
        return repository.findAll();
    }

    public TemporadaPuntoComercial buscar(Integer id) {
        return repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "Asociación no encontrada"
            ));
    }

    public List<TemporadaPuntoComercial> listarPorTemporada(Integer id) {
        return repository.findByTemporadaIdTemporada(id);
    }

    public List<TemporadaPuntoComercial> listarPorPunto(Integer id) {
        return repository.findByPuntoComercialIdPuntoComercial(id);
    }

    public TemporadaPuntoComercial guardar(
        TemporadaPuntoComercial asociacion
    ) {
        if (asociacion.getTemporada() == null ||
            asociacion.getTemporada().getIdTemporada() == null) {
            throw new IllegalArgumentException("Debe indicar una temporada");
        }

        if (asociacion.getPuntoComercial() == null ||
            asociacion.getPuntoComercial().getIdPuntoComercial() == null) {
            throw new IllegalArgumentException("Debe indicar un punto comercial");
        }

        Integer idTemporada = asociacion.getTemporada().getIdTemporada();
        Integer idPunto = asociacion.getPuntoComercial().getIdPuntoComercial();

        Temporada temporada = temporadaRepository.findById(idTemporada)
            .filter(t -> Boolean.TRUE.equals(t.getEstado()))
            .orElseThrow(() -> new IllegalArgumentException(
                "Temporada no encontrada o inactiva"
            ));

        PuntoComercial punto = puntoRepository.findById(idPunto)
            .filter(p -> Boolean.TRUE.equals(p.getEstado()))
            .orElseThrow(() -> new IllegalArgumentException(
                "Punto comercial no encontrado o inactivo"
            ));

        if (repository.existsByTemporadaIdTemporadaAndPuntoComercialIdPuntoComercial(
            idTemporada, idPunto)) {
            throw new IllegalArgumentException(
                "Esta temporada ya está asociada al punto comercial"
            );
        }

        BigDecimal presupuesto = asociacion.getPresupuesto() == null
            ? BigDecimal.ZERO
            : asociacion.getPresupuesto();

        if (presupuesto.signum() < 0) {
            throw new IllegalArgumentException("Presupuesto no válido");
        }

        asociacion.setTemporada(temporada);
        asociacion.setPuntoComercial(punto);
        asociacion.setPresupuesto(presupuesto);

        if (asociacion.getEstado() == null) {
            asociacion.setEstado(true);
        }

        return repository.save(asociacion);
    }

    public TemporadaPuntoComercial actualizar(
        Integer id,
        TemporadaPuntoComercial datos
    ) {
        TemporadaPuntoComercial asociacion = buscar(id);

        BigDecimal presupuesto = datos.getPresupuesto() == null
            ? BigDecimal.ZERO
            : datos.getPresupuesto();

        if (presupuesto.signum() < 0) {
            throw new IllegalArgumentException("Presupuesto no válido");
        }

        asociacion.setEstrategiaComercial(datos.getEstrategiaComercial());
        asociacion.setPresupuesto(presupuesto);

        return repository.save(asociacion);
    }

    public TemporadaPuntoComercial cambiarEstado(
        Integer id,
        Boolean estado
    ) {
        if (estado == null) {
            throw new IllegalArgumentException("Debe indicar el estado");
        }

        TemporadaPuntoComercial asociacion = buscar(id);
        asociacion.setEstado(estado);

        return repository.save(asociacion);
    }
}
