package com.damianquilezmesa.proyectointermodular.modelo;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidad JPA que representa un grupo de estudiantes dentro de un ciclo
 * formativo.
 *
 * <p>
 * Un grupo se identifica por su código único y está compuesto por el número de
 * curso y el {@link Ciclo} al que pertenece.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Entity
@Table(name = "grupo")
public class Grupo {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false, unique = true, length = 20)
	private String codigo;
	@Column(name = "num_curso", nullable = false)
	private int numCurso;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ciclo_id", nullable = false)
	private Ciclo ciclo;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String c) {
		this.codigo = c;
	}

	public int getNumCurso() {
		return numCurso;
	}

	public void setNumCurso(int n) {
		this.numCurso = n;
	}

	public Ciclo getCiclo() {
		return ciclo;
	}

	public void setCiclo(Ciclo c) {
		this.ciclo = c;
	}

	@Override
	public String toString() {
		return codigo;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (!(o instanceof Grupo g))
			return false;
		return Objects.equals(id, g.id);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id);
	}
}
