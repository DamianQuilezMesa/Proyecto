package com.damianquilezmesa.proyectointermodular.modelo;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Entidad JPA que representa un registro de falta de asistencia de un
 * estudiante durante su Formación en Empresa.
 *
 * <p>Cada falta está asociada a una {@link FormacionEmpresa}, incluye
 * la fecha, el tipo de falta, si está justificada y, opcionalmente,
 * la ruta del justificante y observaciones adicionales.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Entity
@Table(name = "falta_asistencia")
public class FaltaAsistencia {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "formacion_id", nullable = false)
    private FormacionEmpresa formacion;

    @Column(nullable = false)
    private LocalDate fecha;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_falta", nullable = false)
    private TipoFalta tipoFalta;

    private boolean justificada = false;

    @Column(name = "ruta_justificante", length = 500)
    private String rutaJustificante;

    @Column(length = 300)
    private String observaciones;

    public enum TipoFalta { ENFERMEDAD, EXAMEN, DEBER_INEXCUSABLE, OTRO }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public FormacionEmpresa getFormacion() { return formacion; }
    public void setFormacion(FormacionEmpresa f) { this.formacion = f; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate f) { this.fecha = f; }
    public TipoFalta getTipoFalta() { return tipoFalta; }
    public void setTipoFalta(TipoFalta t) { this.tipoFalta = t; }
    public boolean isJustificada() { return justificada; }
    public void setJustificada(boolean j) { this.justificada = j; }
    public String getRutaJustificante() { return rutaJustificante; }
    public void setRutaJustificante(String r) { this.rutaJustificante = r; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String o) { this.observaciones = o; }

    @Override public boolean equals(Object o) { if (this == o) return true; if (!(o instanceof FaltaAsistencia f)) return false; return Objects.equals(id, f.id); }
    @Override public int hashCode() { return Objects.hash(id); }
}
