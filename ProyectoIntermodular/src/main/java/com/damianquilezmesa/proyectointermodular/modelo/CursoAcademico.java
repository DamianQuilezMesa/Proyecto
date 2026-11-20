package com.damianquilezmesa.proyectointermodular.modelo;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidad JPA que representa un curso académico.
 *
 * <p>
 * Un curso académico se define por su año de inicio, año de fin y un indicador
 * de si es el curso activo en el sistema actualmente.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Entity
@Table(name = "curso_academico")
public class CursoAcademico {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(name = "anio_inicio", nullable = false)
	private int anioInicio;
	@Column(name = "anio_fin", nullable = false)
	private int anioFin;
	private boolean activo = false;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public int getAnioInicio() {
		return anioInicio;
	}

	public void setAnioInicio(int a) {
		this.anioInicio = a;
	}

	public int getAnioFin() {
		return anioFin;
	}

	public void setAnioFin(int a) {
		this.anioFin = a;
	}

	public boolean isActivo() {
		return activo;
	}

	public void setActivo(boolean a) {
		this.activo = a;
	}

	@Override
	public String toString() {
		return anioInicio + "/" + anioFin;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (!(o instanceof CursoAcademico c))
			return false;
		return Objects.equals(id, c.id);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id);
	}
}
