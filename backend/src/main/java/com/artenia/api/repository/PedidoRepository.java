package com.artenia.api.repository;

import com.artenia.api.entity.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    List<Pedido> findByClienteIdCliente(Integer idCliente);

    boolean existsByNumeroPedido(String numeroPedido);
}
