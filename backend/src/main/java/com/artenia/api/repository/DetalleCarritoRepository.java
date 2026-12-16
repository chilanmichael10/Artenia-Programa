package com.artenia.api.repository;

import com.artenia.api.entity.DetalleCarrito;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DetalleCarritoRepository
        extends JpaRepository<DetalleCarrito, Integer> {

    List<DetalleCarrito> findByCarritoIdCarrito(Integer idCarrito);

    Optional<DetalleCarrito> findByCarritoIdCarritoAndProductoIdProducto(
        Integer idCarrito,
        Integer idProducto
    );

}
