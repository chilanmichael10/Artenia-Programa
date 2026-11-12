package com.artenia.api.repository;

import com.artenia.api.entity.TemporadaPuntoComercial;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TemporadaPuntoComercialRepository
        extends JpaRepository<TemporadaPuntoComercial, Integer> {

    List<TemporadaPuntoComercial> findByTemporadaIdTemporada(Integer idTemporada);

    List<TemporadaPuntoComercial> findByPuntoComercialIdPuntoComercial(Integer idPuntoComercial);

    boolean existsByTemporadaIdTemporadaAndPuntoComercialIdPuntoComercial(
        Integer idTemporada,
        Integer idPuntoComercial
    );
}
