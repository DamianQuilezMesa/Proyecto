package com.damianquilezmesa.proyectointermodular.modelo;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Entidad JPA que representa la valoración que un estudiante realiza sobre la
 * empresa donde ha completado su Formación en Empresa.
 *
 * <p>
 * La valoración incluye una puntuación del 1 al 5 en cuatro dimensiones clave
 * del periodo formativo, además de un comentario libre. Es anónima de cara al
 * tutor de empresa: solo el Administrador y el Tutor Docente pueden ver los
 * datos del estudiante que la emitió.
 *
 * <p>
 * Solo se permite una valoración por formación: la restricción se aplica a
 * nivel de base de datos con {@code UNIQUE(formacion_id)}.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 * @see FormacionEmpresa
 */
@Entity
@Table(name = "valoracion_empresa", uniqueConstraints = @UniqueConstraint(columnNames = "formacion_id"))
public class ValoracionEmpresa {

	/** Identificador único generado automáticamente. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/**
	 * Formación a la que pertenece esta valoración. Relación obligatoria, única por
	 * formación (un estudiante solo puede valorar una vez).
	 */
	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "formacion_id", nullable = false, unique = true)
	private FormacionEmpresa formacion;

	/** Fecha en la que se realizó la valoración. */
	@Column(name = "fecha_valoracion", nullable = false)
	private LocalDate fechaValoracion = LocalDate.now();

	/**
	 * Puntuación de la organización y ambiente de trabajo (1–5). Evalúa si el
	 * entorno laboral fue adecuado y acogedor.
	 */
	@Column(name = "nota_organizacion", nullable = false)
	private int notaOrganizacion;

	/**
	 * Puntuación del aprendizaje obtenido durante la formación (1–5). Evalúa si las
	 * tareas realizadas se correspondieron con el ciclo formativo.
	 */
	@Column(name = "nota_aprendizaje", nullable = false)
	private int notaAprendizaje;

	/**
	 * Puntuación del trato recibido por el tutor de empresa y el equipo (1–5).
	 * Evalúa la calidad del acompañamiento profesional.
	 */
	@Column(name = "nota_trato", nullable = false)
	private int notaTrato;

	/**
	 * Puntuación global de la satisfacción general con la empresa (1–5). Resumen
	 * holístico de la experiencia.
	 */
	@Column(name = "nota_satisfaccion", nullable = false)
	private int notaSatisfaccion;

	/**
	 * Comentario libre del estudiante sobre su experiencia formativa. Puede ser
	 * {@code null} si el estudiante decide no dejarlo.
	 */
	@Column(columnDefinition = "TEXT")
	private String comentario;

	// ── Getters y setters ────────────────────────────────────────────────────

	/** @return identificador único de la valoración */
	public Long getId() {
		return id;
	}

	/** @param id identificador único */
	public void setId(Long id) {
		this.id = id;
	}

	/** @return formación asociada a esta valoración */
	public FormacionEmpresa getFormacion() {
		return formacion;
	}

	/** @param f formación a la que pertenece la valoración */
	public void setFormacion(FormacionEmpresa f) {
		this.formacion = f;
	}

	/** @return fecha en que se realizó la valoración */
	public LocalDate getFechaValoracion() {
		return fechaValoracion;
	}

	/** @param f fecha de valoración */
	public void setFechaValoracion(LocalDate f) {
		this.fechaValoracion = f;
	}

	/** @return puntuación de organización y ambiente (1–5) */
	public int getNotaOrganizacion() {
		return notaOrganizacion;
	}

	/** @param n puntuación de organización (1–5) */
	public void setNotaOrganizacion(int n) {
		this.notaOrganizacion = n;
	}

	/** @return puntuación de aprendizaje obtenido (1–5) */
	public int getNotaAprendizaje() {
		return notaAprendizaje;
	}

	/** @param n puntuación de aprendizaje (1–5) */
	public void setNotaAprendizaje(int n) {
		this.notaAprendizaje = n;
	}

	/** @return puntuación del trato recibido (1–5) */
	public int getNotaTrato() {
		return notaTrato;
	}

	/** @param n puntuación de trato (1–5) */
	public void setNotaTrato(int n) {
		this.notaTrato = n;
	}

	/** @return puntuación de satisfacción general (1–5) */
	public int getNotaSatisfaccion() {
		return notaSatisfaccion;
	}

	/** @param n puntuación de satisfacción (1–5) */
	public void setNotaSatisfaccion(int n) {
		this.notaSatisfaccion = n;
	}

	/** @return comentario libre del estudiante, puede ser {@code null} */
	public String getComentario() {
		return comentario;
	}

	/** @param c comentario libre */
	public void setComentario(String c) {
		this.comentario = c;
	}

	/**
	 * Calcula la media aritmética de las cuatro puntuaciones.
	 *
	 * @return media entre 1.0 y 5.0, redondeada a un decimal
	 */
	public double getMediaTotal() {
		return Math.round((notaOrganizacion + notaAprendizaje + notaTrato + notaSatisfaccion) / 4.0 * 10) / 10.0;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (!(o instanceof ValoracionEmpresa v))
			return false;
		return Objects.equals(id, v.id);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id);
	}

	@Override
	public String toString() {
		return "Valoración #" + id + " — media: " + getMediaTotal();
	}
}
