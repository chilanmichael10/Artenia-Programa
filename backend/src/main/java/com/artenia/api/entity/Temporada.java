package com.artenia.api.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "temporadas")
public class Temporada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_temporada")
    private Integer idTemporada;

    @Column(name = "nombre", nullable = false, length = 120)
    private String nombre;

    @Column(name = "tipo_temporada", nullable = false, length = 20)
    private String tipoTemporada;

    @Column(name = "nivel_demanda", nullable = false, length = 10)
    private String nivelDemanda;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "estado", nullable = false)
    private Boolean estado = true;

    public Temporada() {}

    public Integer getIdTemporada() { return idTemporada; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTipoTemporada() { return tipoTemporada; }
    public void setTipoTemporada(String tipoTemporada) { this.tipoTemporada = tipoTemporada; }
    public String getNivelDemanda() { return nivelDemanda; }
    public void setNivelDemanda(String nivelDemanda) { this.nivelDemanda = nivelDemanda; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Boolean getEstado() { return estado; }
    public void setEstado(Boolean estado) { this.estado = estado; }
}
