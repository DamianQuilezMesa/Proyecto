package com.damianquilezmesa.proyectointermodular.modelo;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidad JPA que representa un ciclo formativo.
 *
 * <p>
 * Un ciclo formativo se identifica por su código único, su nombre completo y su
 * modalidad (presencial, semipresencial, a distancia, etc.).
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Entity
@Table(name = "ciclo")
public class Ciclo {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false, unique = true, length = 20)
	private String codigo;
	@Column(nullable = false, length = 100)
	private String nombre;
	@Column(nullable = false, length = 30)
	private String modalidad;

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

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String n) {
		this.nombre = n;
	}

	public String getModalidad() {
		return modalidad;
	}

	public void setModalidad(String m) {
		this.modalidad = m;
	}

	@Override
	public String toString() {
		return nombre + " (" + modalidad + ")";
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (!(o instanceof Ciclo c))
			return false;
		return Objects.equals(id, c.id);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id);
	}
}
