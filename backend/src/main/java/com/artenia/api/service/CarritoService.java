package com.artenia.api.service;

import com.artenia.api.entity.*;
import com.artenia.api.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class CarritoService {

    private final CarritoRepository carritoRepository;
    private final DetalleCarritoRepository detalleRepository;
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;
    private final InventarioRepository inventarioRepository;

    public CarritoService(
        CarritoRepository carritoRepository,
        DetalleCarritoRepository detalleRepository,
        ClienteRepository clienteRepository,
        UsuarioRepository usuarioRepository,
        ProductoRepository productoRepository,
        InventarioRepository inventarioRepository
    ) {
        this.carritoRepository = carritoRepository;
        this.detalleRepository = detalleRepository;
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
        this.productoRepository = productoRepository;
        this.inventarioRepository = inventarioRepository;
    }

        private ResponseStatusException error(
        HttpStatus estado,
        String mensaje
    ) {
    return new ResponseStatusException(
        Objects.requireNonNull(estado),
        Objects.requireNonNull(mensaje)
    );
    }

    private Cliente clienteActual() {

        Authentication autenticacion =
            SecurityContextHolder.getContext().getAuthentication();

        if (autenticacion == null
            || !autenticacion.isAuthenticated()
            || !(autenticacion.getPrincipal() instanceof String)) {
            throw error(HttpStatus.UNAUTHORIZED, "Debe iniciar sesion");
        }

        String correo = autenticacion.getName();

        Usuario usuario = usuarioRepository.findByCorreo(correo)
            .orElseThrow(() ->
                error(HttpStatus.UNAUTHORIZED, "Usuario no encontrado")
            );

        if (!Boolean.TRUE.equals(usuario.getEstado())) {
            throw error(HttpStatus.FORBIDDEN, "Usuario inactivo");
        }

        return clienteRepository
            .findByUsuarioIdUsuario(usuario.getIdUsuario())
            .orElseThrow(() ->
                error(HttpStatus.FORBIDDEN, "No existe perfil de cliente")
            );
    }

    private Carrito obtenerOCrearCarrito(Cliente cliente) {

        return carritoRepository
            .findByClienteIdClienteAndEstado(
                cliente.getIdCliente(),
                "ACTIVO"
            )
            .orElseGet(() -> {
                Carrito carrito = new Carrito();
                carrito.setCliente(cliente);
                return carritoRepository.save(carrito);
            });
    }

    private Producto productoDisponible(Integer idProducto) {

        Producto producto = productoRepository.findById(
        Objects.requireNonNull(idProducto, "El ID del producto es obligatorio")
    )
            .orElseThrow(() ->
                error(HttpStatus.NOT_FOUND, "Producto no encontrado")
            );

        if (!Boolean.TRUE.equals(producto.getEstado())) {
            throw error(HttpStatus.BAD_REQUEST, "Producto inactivo");
        }

        return producto;
    }

    private void validarStock(
        Integer idProducto,
        Integer cantidad
    ) {

        Inventario inventario = inventarioRepository
            .findByProductoIdProducto(idProducto)
            .orElseThrow(() ->
                error(HttpStatus.BAD_REQUEST, "Producto sin inventario")
            );

        if (inventario.getStockActual() == null
            || cantidad > inventario.getStockActual()) {
            throw error(
                HttpStatus.BAD_REQUEST,
                "Cantidad superior al stock disponible"
            );
        }
    }

    @Transactional
    public Map<String, Object> agregar(
        Integer idProducto,
        Integer cantidad
    ) {

        if (idProducto == null || cantidad == null || cantidad <= 0) {
            throw error(HttpStatus.BAD_REQUEST, "Datos invalidos");
        }

        Cliente cliente = clienteActual();
        Producto producto = productoDisponible(idProducto);
        Carrito carrito = obtenerOCrearCarrito(cliente);

        DetalleCarrito detalle = detalleRepository
            .findByCarritoIdCarritoAndProductoIdProducto(
                carrito.getIdCarrito(),
                idProducto
            )
            .orElseGet(() -> {
                DetalleCarrito nuevo = new DetalleCarrito();
                nuevo.setCarrito(carrito);
                nuevo.setProducto(producto);
                nuevo.setCantidad(0);
                return nuevo;
            });

        int nuevaCantidad;

        try {
            nuevaCantidad = Math.addExact(
                detalle.getCantidad(),
                cantidad
            );
        } catch (ArithmeticException e) {
            throw error(HttpStatus.BAD_REQUEST, "Cantidad demasiado grande");
        }

        validarStock(idProducto, nuevaCantidad);

        detalle.setCantidad(nuevaCantidad);
        detalleRepository.save(detalle);

        return construirResumen(carrito);
    }

    @Transactional
    public Map<String, Object> cambiarCantidad(
        Integer idProducto,
        Integer cantidad
    ) {

        if (idProducto == null || cantidad == null || cantidad <= 0) {
            throw error(HttpStatus.BAD_REQUEST, "Cantidad invalida");
        }

        Carrito carrito = obtenerOCrearCarrito(clienteActual());
        productoDisponible(idProducto);

        DetalleCarrito detalle = detalleRepository
            .findByCarritoIdCarritoAndProductoIdProducto(
                carrito.getIdCarrito(),
                idProducto
            )
            .orElseThrow(() ->
                error(HttpStatus.NOT_FOUND, "Producto no esta en carrito")
            );

        validarStock(idProducto, cantidad);

        detalle.setCantidad(cantidad);
        detalleRepository.save(detalle);

        return construirResumen(carrito);
    }

    @Transactional
    public Map<String, Object> eliminar(Integer idProducto) {

        if (idProducto == null) {
            throw error(HttpStatus.BAD_REQUEST, "Producto invalido");
        }

        Carrito carrito = obtenerOCrearCarrito(clienteActual());

        DetalleCarrito detalle = detalleRepository
            .findByCarritoIdCarritoAndProductoIdProducto(
                carrito.getIdCarrito(),
                idProducto
            )
            .orElseThrow(() ->
                error(HttpStatus.NOT_FOUND, "Producto no esta en carrito")
            );

        detalleRepository.delete(
        Objects.requireNonNull(detalle, "El detalle del carrito es obligatorio")
    );
        detalleRepository.flush();

        return construirResumen(carrito);
    }

    @Transactional
    public Map<String, Object> consultar() {
        Carrito carrito = obtenerOCrearCarrito(clienteActual());
        return construirResumen(carrito);
    }

    private Map<String, Object> construirResumen(Carrito carrito) {

        List<DetalleCarrito> detalles = detalleRepository
            .findByCarritoIdCarrito(carrito.getIdCarrito());

        BigDecimal total = BigDecimal.ZERO;
        int cantidadProductos = 0;

        List<Map<String, Object>> productos = new java.util.ArrayList<>();

        for (DetalleCarrito detalle : detalles) {

            Producto producto = detalle.getProducto();
            BigDecimal precio = producto.getPrecio();

            BigDecimal subtotal = precio.multiply(
                BigDecimal.valueOf(detalle.getCantidad())
            );

            total = total.add(subtotal);
            cantidadProductos += detalle.getCantidad();

            Map<String, Object> item = new LinkedHashMap<>();

            item.put("idProducto", producto.getIdProducto());
            item.put("nombre", producto.getNombre());
            item.put("imagenUrl", producto.getImagenUrl());
            item.put("precio", precio);
            item.put("cantidad", detalle.getCantidad());
            item.put("subtotal", subtotal);

            productos.add(item);
        }

        Map<String, Object> resumen = new LinkedHashMap<>();

        resumen.put("idCarrito", carrito.getIdCarrito());
        resumen.put("estado", carrito.getEstado());
        resumen.put("productos", productos);
        resumen.put("cantidadProductos", cantidadProductos);
        resumen.put("total", total);

        return resumen;
    }
}
