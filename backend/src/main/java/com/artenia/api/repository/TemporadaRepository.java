package com.artenia.api.repository;

import com.artenia.api.entity.Temporada;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TemporadaRepository extends JpaRepository<Temporada, Integer> {

    List<Temporada> findByEstadoTrue();

    List<Temporada> findByTipoTemporada(String tipoTemporada);

    List<Temporada> findByNivelDemanda(String nivelDemanda);
}
