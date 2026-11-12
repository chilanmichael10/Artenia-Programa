package com.artenia.api.service;

import com.artenia.api.entity.Pago;
import com.artenia.api.entity.Pedido;
import com.artenia.api.repository.PagoRepository;
import com.artenia.api.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PagoService {

    private final PagoRepository repository;
    private final PedidoRepository pedidoRepository;

    public PagoService(
        PagoRepository repository,
        PedidoRepository pedidoRepository
    ) {
        this.repository = repository;
        this.pedidoRepository = pedidoRepository;
    }

    public List<Pago> listar() {
        return repository.findAll();
    }

    public Pago buscar(Integer id) {
        return repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "Pago no encontrado"
            ));
    }

    public List<Pago> listarPorPedido(Integer idPedido) {
        return repository.findByPedidoIdPedido(idPedido);
    }

    public Pago guardar(Pago pago) {

        if (pago.getPedido() == null ||
            pago.getPedido().getIdPedido() == null) {
            throw new IllegalArgumentException("Debe indicar un pedido");
        }

        if (pago.getMonto() == null ||
            pago.getMonto().signum() <= 0) {
            throw new IllegalArgumentException("Monto de pago no válido");
        }

        if (pago.getMetodoPago() == null ||
            pago.getMetodoPago().isBlank()) {
            throw new IllegalArgumentException("Debe indicar el método de pago");
        }

        if (pago.getEstadoPago() == null ||
            pago.getEstadoPago().isBlank()) {
            throw new IllegalArgumentException("Debe indicar el estado del pago");
        }

        Pedido pedido = pedidoRepository.findById(
            pago.getPedido().getIdPedido()
        ).orElseThrow(() -> new IllegalArgumentException(
            "Pedido no encontrado"
        ));

        pago.setPedido(pedido);

        return repository.save(pago);
    }
}
