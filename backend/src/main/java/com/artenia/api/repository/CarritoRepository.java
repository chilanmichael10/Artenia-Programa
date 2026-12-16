package com.artenia.api.repository;

import com.artenia.api.entity.Carrito;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CarritoRepository extends JpaRepository<Carrito, Integer> {

    Optional<Carrito> findByClienteIdClienteAndEstado(
        Integer idCliente,
        String estado
    );

}
