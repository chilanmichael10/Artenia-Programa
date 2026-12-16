
package com.artenia.api.service;

import com.artenia.api.entity.Cliente;
import com.artenia.api.entity.Pedido;
import com.artenia.api.repository.ClienteRepository;
import com.artenia.api.repository.PedidoRepository;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class PedidoService {

    private final PedidoRepository repository;
    private final ClienteRepository clienteRepository;

    private static final List<String> ESTADOS = List.of(
        "PENDIENTE",
        "CONFIRMADO",
        "PREPARANDO",
        "ENVIADO",
        "ENTREGADO",
        "CANCELADO"
    );

    public PedidoService(
        PedidoRepository repository,
        ClienteRepository clienteRepository
    ) {
        this.repository = repository;
        this.clienteRepository = clienteRepository;
    }

    public List<Pedido> listar() {
        return repository.findAll();
    }

    public Pedido buscar(Integer id) {

        Objects.requireNonNull(
            id,
            "El ID del pedido es obligatorio"
        );

        return repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "Pedido no encontrado"
            ));
    }

    public List<Pedido> listarPorCliente(Integer idCliente) {

        Objects.requireNonNull(
            idCliente,
            "El ID del cliente es obligatorio"
        );

        return repository.findByClienteIdCliente(idCliente);
    }

    public Pedido guardar(Pedido pedido) {

        Objects.requireNonNull(
            pedido,
            "Los datos del pedido son obligatorios"
        );

        if (pedido.getCliente() == null ||
            pedido.getCliente().getIdCliente() == null) {
            throw new IllegalArgumentException(
                "Debe indicar un cliente"
            );
        }

        Integer idCliente = Objects.requireNonNull(
            pedido.getCliente().getIdCliente()
        );

        Cliente cliente = clienteRepository.findById(idCliente)
            .orElseThrow(() -> new IllegalArgumentException(
                "Cliente no encontrado"
            ));

        if (pedido.getSubtotal() == null ||
            pedido.getSubtotal().signum() < 0) {
            throw new IllegalArgumentException("Subtotal no válido");
        }

        BigDecimal descuento = pedido.getDescuento() == null
            ? BigDecimal.ZERO
            : pedido.getDescuento();

        if (descuento.signum() < 0 ||
            descuento.compareTo(pedido.getSubtotal()) > 0) {
            throw new IllegalArgumentException("Descuento no válido");
        }

        pedido.setCliente(cliente);
        pedido.setDescuento(descuento);
        pedido.setTotal(pedido.getSubtotal().subtract(descuento));

        if (pedido.getNumeroPedido() == null ||
            pedido.getNumeroPedido().isBlank()) {
            String numero;
            do {
                numero = "PED-" + UUID.randomUUID()
                    .toString().substring(0, 12).toUpperCase();
            } while (repository.existsByNumeroPedido(numero));

            pedido.setNumeroPedido(numero);
        } else if (repository.existsByNumeroPedido(
            pedido.getNumeroPedido())) {
            throw new IllegalArgumentException(
                "El número de pedido ya existe"
            );
        }

        if (pedido.getEstadoPedido() == null ||
            pedido.getEstadoPedido().isBlank()) {
            pedido.setEstadoPedido("PENDIENTE");
        } else {
            pedido.setEstadoPedido(
                pedido.getEstadoPedido().toUpperCase()
            );
        }

        validarEstado(pedido.getEstadoPedido());

        return repository.save(pedido);
    }

    public Pedido cambiarEstado(Integer id, String estado) {

        Pedido pedido = buscar(id);

        if (estado == null) {
            throw new IllegalArgumentException("Debe indicar un estado");
        }

        String nuevoEstado = estado.toUpperCase();
        validarEstado(nuevoEstado);

        pedido.setEstadoPedido(nuevoEstado);

        return repository.save(pedido);
    }

    private void validarEstado(String estado) {
        if (!ESTADOS.contains(estado)) {
            throw new IllegalArgumentException(
                "Estado de pedido no válido"
            );
        }
    }
}
