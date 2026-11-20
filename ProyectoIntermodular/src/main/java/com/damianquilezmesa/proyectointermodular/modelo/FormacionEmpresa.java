package com.damianquilezmesa.proyectointermodular.modelo;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Entidad JPA que representa la asignación de un estudiante a una empresa para
 * realizar la Formación en Empresa.
 *
 * <p>
 * Relaciona estudiante, empresa, tutor de empresa y tutor docente con fechas,
 * período y calificación.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Entity
@Table(name = "formacion_empresa")
public class FormacionEmpresa {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "estudiante_id", nullable = false)
	private Estudiante estudiante;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "tutor_empresa_id", nullable = false)
	private TutorEmpresa tutorEmpresa;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "tutor_docente_id", nullable = false)
	private TutorDocente tutorDocente;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "empresa_id", nullable = false)
	private Empresa empresa;

	@Column(name = "fecha_inicio", nullable = false)
	private LocalDate fechaInicio;

	@Column(name = "fecha_fin", nullable = false)
	private LocalDate fechaFin;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Periodo periodo = Periodo.ORDINARIO;

	@Column(precision = 4, scale = 2)
	private BigDecimal calificacion;

	@Column(columnDefinition = "TEXT")
	private String observaciones;

	private boolean activa = true;

	public enum Periodo {
		ORDINARIO, EXTRAORDINARIO
	}

	// Getters & Setters
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Estudiante getEstudiante() {
		return estudiante;
	}

	public void setEstudiante(Estudiante e) {
		this.estudiante = e;
	}

	public TutorEmpresa getTutorEmpresa() {
		return tutorEmpresa;
	}

	public void setTutorEmpresa(TutorEmpresa t) {
		this.tutorEmpresa = t;
	}

	public TutorDocente getTutorDocente() {
		return tutorDocente;
	}

	public void setTutorDocente(TutorDocente t) {
		this.tutorDocente = t;
	}

	public Empresa getEmpresa() {
		return empresa;
	}

	public void setEmpresa(Empresa e) {
		this.empresa = e;
	}

	public LocalDate getFechaInicio() {
		return fechaInicio;
	}

	public void setFechaInicio(LocalDate f) {
		this.fechaInicio = f;
	}

	public LocalDate getFechaFin() {
		return fechaFin;
	}

	public void setFechaFin(LocalDate f) {
		this.fechaFin = f;
	}

	public Periodo getPeriodo() {
		return periodo;
	}

	public void setPeriodo(Periodo p) {
		this.periodo = p;
	}

	public BigDecimal getCalificacion() {
		return calificacion;
	}

	public void setCalificacion(BigDecimal c) {
		this.calificacion = c;
	}

	public String getObservaciones() {
		return observaciones;
	}

	public void setObservaciones(String o) {
		this.observaciones = o;
	}

	public boolean isActiva() {
		return activa;
	}

	public void setActiva(boolean a) {
		this.activa = a;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (!(o instanceof FormacionEmpresa f))
			return false;
		return Objects.equals(id, f.id);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id);
	}

	@Override
	public String toString() {
		return estudiante != null
				? estudiante.getNombreCompleto() + " → " + (empresa != null ? empresa.getNombre() : "")
				: "Formación #" + id;
	}
}
