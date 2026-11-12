package com.artenia.api.repository;

import com.artenia.api.entity.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PagoRepository extends JpaRepository<Pago, Integer> {

    List<Pago> findByPedidoIdPedido(Integer idPedido);
}
