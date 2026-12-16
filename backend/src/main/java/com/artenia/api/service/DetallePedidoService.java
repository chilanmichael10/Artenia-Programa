
package com.artenia.api.service;

import com.artenia.api.entity.DetallePedido;
import com.artenia.api.entity.Pedido;
import com.artenia.api.entity.Producto;
import com.artenia.api.repository.DetallePedidoRepository;
import com.artenia.api.repository.PedidoRepository;
import com.artenia.api.repository.ProductoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Service
public class DetallePedidoService {

    private final DetallePedidoRepository repository;
    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;

    public DetallePedidoService(
        DetallePedidoRepository repository,
        PedidoRepository pedidoRepository,
        ProductoRepository productoRepository
    ) {
        this.repository = repository;
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
    }

    public List<DetallePedido> listar() {
        return repository.findAll();
    }

    public DetallePedido buscar(Integer id) {

        Objects.requireNonNull(
            id,
            "El ID del detalle es obligatorio"
        );

        return repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "Detalle de pedido no encontrado"
            ));
    }

    public List<DetallePedido> listarPorPedido(Integer idPedido) {

        Objects.requireNonNull(
            idPedido,
            "El ID del pedido es obligatorio"
        );

        return repository.findByPedidoIdPedido(idPedido);
    }

    @Transactional
    public DetallePedido guardar(DetallePedido detalle) {

        Objects.requireNonNull(
            detalle,
            "Los datos del detalle son obligatorios"
        );

        if (detalle.getPedido() == null ||
            detalle.getPedido().getIdPedido() == null) {
            throw new IllegalArgumentException("Debe indicar un pedido");
        }

        if (detalle.getProducto() == null ||
            detalle.getProducto().getIdProducto() == null) {
            throw new IllegalArgumentException("Debe indicar un producto");
        }

        if (detalle.getCantidad() == null || detalle.getCantidad() <= 0) {
            throw new IllegalArgumentException("Cantidad no válida");
        }

        Integer idPedido = Objects.requireNonNull(
            detalle.getPedido().getIdPedido()
        );

        Integer idProducto = Objects.requireNonNull(
            detalle.getProducto().getIdProducto()
        );

        Pedido pedido = pedidoRepository.findById(idPedido)
            .orElseThrow(() -> new IllegalArgumentException(
                "Pedido no encontrado"
            ));

        if ("CANCELADO".equals(pedido.getEstadoPedido()) ||
            "ENTREGADO".equals(pedido.getEstadoPedido())) {
            throw new IllegalArgumentException(
                "No se pueden modificar los detalles de este pedido"
            );
        }

        Producto producto = productoRepository.findById(idProducto)
            .filter(p -> Boolean.TRUE.equals(p.getEstado()))
            .orElseThrow(() -> new IllegalArgumentException(
                "Producto no encontrado o inactivo"
            ));

        detalle.setPedido(pedido);
        detalle.setProducto(producto);
        detalle.setPrecioUnitario(producto.getPrecio());

        BigDecimal subtotal = producto.getPrecio()
            .multiply(BigDecimal.valueOf(detalle.getCantidad()));

        detalle.setSubtotal(subtotal);

        DetallePedido guardado = repository.save(detalle);

        actualizarTotales(pedido);

        return guardado;
    }

    @Transactional
    public DetallePedido actualizar(Integer id, DetallePedido datos) {

        Objects.requireNonNull(
            datos,
            "Los datos de actualización son obligatorios"
        );

        DetallePedido detalle = buscar(id);

        if (datos.getProducto() != null &&
            datos.getProducto().getIdProducto() != null) {
            detalle.setProducto(datos.getProducto());
        }

        detalle.setCantidad(datos.getCantidad());

        return guardar(detalle);
    }

    @Transactional
    public void eliminar(Integer id) {

        DetallePedido detalle = buscar(id);
        Pedido pedido = detalle.getPedido();

        repository.delete(detalle);

        actualizarTotales(pedido);
    }

    private void actualizarTotales(Pedido pedido) {

        Objects.requireNonNull(
            pedido,
            "El pedido es obligatorio para actualizar sus totales"
        );

        Integer idPedido = Objects.requireNonNull(
            pedido.getIdPedido(),
            "El ID del pedido es obligatorio"
        );

        BigDecimal subtotal = repository
            .findByPedidoIdPedido(idPedido)
            .stream()
            .map(detalle -> Objects.requireNonNull(
                detalle.getSubtotal(),
                "El subtotal del detalle no puede ser nulo"
            ))
            .reduce(
                BigDecimal.ZERO,
                (acumulado, valor) -> acumulado.add(valor)
            );

        BigDecimal descuento = pedido.getDescuento() == null
            ? BigDecimal.ZERO
            : pedido.getDescuento();

        if (descuento.compareTo(subtotal) > 0) {
            throw new IllegalArgumentException(
                "El descuento supera el subtotal del pedido"
            );
        }

        pedido.setSubtotal(subtotal);
        pedido.setTotal(subtotal.subtract(descuento));

        pedidoRepository.save(pedido);
    }
}
