package com.artenia.api.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(
    name = "temporada_punto_comercial",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_temporada_punto",
        columnNames = {"id_temporada", "id_punto_comercial"}
    )
)
public class TemporadaPuntoComercial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_temporada_punto")
    private Integer idTemporadaPunto;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_temporada", nullable = false)
    private Temporada temporada;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_punto_comercial", nullable = false)
    private PuntoComercial puntoComercial;

    @Column(name = "estrategia_comercial")
    private String estrategiaComercial;

    @Column(name = "presupuesto", nullable = false, precision = 10, scale = 2)
    private BigDecimal presupuesto = BigDecimal.ZERO;

    @Column(name = "estado", nullable = false)
    private Boolean estado = true;

    public TemporadaPuntoComercial() {}

    public Integer getIdTemporadaPunto() { return idTemporadaPunto; }

    public Temporada getTemporada() { return temporada; }
    public void setTemporada(Temporada temporada) { this.temporada = temporada; }

    public PuntoComercial getPuntoComercial() { return puntoComercial; }
    public void setPuntoComercial(PuntoComercial puntoComercial) { this.puntoComercial = puntoComercial; }

    public String getEstrategiaComercial() { return estrategiaComercial; }
    public void setEstrategiaComercial(String estrategiaComercial) { this.estrategiaComercial = estrategiaComercial; }

    public BigDecimal getPresupuesto() { return presupuesto; }
    public void setPresupuesto(BigDecimal presupuesto) { this.presupuesto = presupuesto; }

    public Boolean getEstado() { return estado; }
    public void setEstado(Boolean estado) { this.estado = estado; }
}
