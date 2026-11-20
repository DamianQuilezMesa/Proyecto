package com.damianquilezmesa.proyectointermodular.modelo;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidad JPA que representa una empresa colaboradora en el programa de
 * Formación en Empresa.
 *
 * <p>
 * Almacena los datos identificativos y de contacto de la empresa (nombre, CIF,
 * dirección, teléfono, email y sector), así como su estado activo/inactivo.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Entity
@Table(name = "empresa")
public class Empresa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false, length = 150)
	private String nombre;
	@Column(nullable = false, unique = true, length = 20)
	private String cif;
	@Column(length = 200)
	private String direccion;
	@Column(length = 20)
	private String telefono;
	@Column(length = 150)
	private String email;
	@Column(length = 100)
	private String sector;
	private boolean activa = true;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String n) {
		this.nombre = n;
	}

	public String getCif() {
		return cif;
	}

	public void setCif(String c) {
		this.cif = c;
	}

	public String getDireccion() {
		return direccion;
	}

	public void setDireccion(String d) {
		this.direccion = d;
	}

	public String getTelefono() {
		return telefono;
	}

	public void setTelefono(String t) {
		this.telefono = t;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String e) {
		this.email = e;
	}

	public String getSector() {
		return sector;
	}

	public void setSector(String s) {
		this.sector = s;
	}

	public boolean isActiva() {
		return activa;
	}

	public void setActiva(boolean a) {
		this.activa = a;
	}

	@Override
	public String toString() {
		return nombre;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (!(o instanceof Empresa e))
			return false;
		return Objects.equals(id, e.id);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id);
	}
}
