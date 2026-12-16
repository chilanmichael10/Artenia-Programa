package com.artenia.api.service;

import com.artenia.api.entity.PuntoComercial;
import com.artenia.api.repository.PuntoComercialRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Objects;

@Service
public class PuntoComercialService {

    private final PuntoComercialRepository repository;

    public PuntoComercialService(PuntoComercialRepository repository) {
        this.repository = repository;
    }

    public List<PuntoComercial> listar() {
        return repository.findAll();
    }

    public List<PuntoComercial> listarActivos() {
        return repository.findByEstadoTrue();
    }

    public PuntoComercial buscar(Integer id) {

    Objects.requireNonNull(
        id,
        "El ID del punto comercial es obligatorio"
    );

    return repository.findById(id)
        .orElseThrow(() -> new IllegalArgumentException(
            "Punto comercial no encontrado"
        ));
    }

    public List<PuntoComercial> listarPorTipo(String tipo) {
        validarTipo(tipo);
        return repository.findByTipoUbicacion(tipo.toUpperCase());
    }

    public PuntoComercial guardar(PuntoComercial punto) {

        if (punto.getNombre() == null ||
            punto.getNombre().isBlank()) {
            throw new IllegalArgumentException(
                "El nombre es obligatorio"
            );
        }

        if (punto.getTipoUbicacion() == null) {
            throw new IllegalArgumentException(
                "Debe indicar el tipo de ubicación"
            );
        }

        validarTipo(punto.getTipoUbicacion());

        punto.setTipoUbicacion(
            punto.getTipoUbicacion().toUpperCase()
        );

        if (punto.getEstado() == null) {
            punto.setEstado(true);
        }

        return repository.save(punto);
    }

    public PuntoComercial actualizar(Integer id, PuntoComercial datos) {

        PuntoComercial punto = buscar(id);

        if (datos.getNombre() == null ||
            datos.getNombre().isBlank()) {
            throw new IllegalArgumentException(
                "El nombre es obligatorio"
            );
        }

        validarTipo(datos.getTipoUbicacion());

        punto.setNombre(datos.getNombre());
        punto.setTipoUbicacion(datos.getTipoUbicacion().toUpperCase());
        punto.setProvincia(datos.getProvincia());
        punto.setCiudad(datos.getCiudad());
        punto.setDireccion(datos.getDireccion());
        punto.setDescripcion(datos.getDescripcion());

        return repository.save(punto);
    }

    public PuntoComercial cambiarEstado(Integer id, Boolean estado) {
        if (estado == null) {
            throw new IllegalArgumentException(
                "Debe indicar el estado"
            );
        }

        PuntoComercial punto = buscar(id);
        punto.setEstado(estado);

        return repository.save(punto);
    }

    private void validarTipo(String tipo) {
        if (tipo == null ||
            (!tipo.equalsIgnoreCase("MATRIZ") &&
             !tipo.equalsIgnoreCase("PUNTO_TEMPORAL"))) {
            throw new IllegalArgumentException(
                "Tipo permitido: MATRIZ o PUNTO_TEMPORAL"
            );
        }
    }
}
