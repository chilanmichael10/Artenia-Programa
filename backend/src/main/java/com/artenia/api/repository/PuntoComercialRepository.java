package com.artenia.api.repository;

import com.artenia.api.entity.PuntoComercial;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PuntoComercialRepository
        extends JpaRepository<PuntoComercial, Integer> {

    List<PuntoComercial> findByEstadoTrue();

    List<PuntoComercial> findByTipoUbicacion(String tipoUbicacion);
}
