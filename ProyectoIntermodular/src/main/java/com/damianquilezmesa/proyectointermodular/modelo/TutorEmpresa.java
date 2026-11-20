package com.damianquilezmesa.proyectointermodular.modelo;

import jakarta.persistence.*;

/**
 * Entidad JPA que extiende {@link Usuario} para representar a un tutor de
 * empresa.
 *
 * <p>
 * El tutor de empresa es el responsable dentro de la empresa colaboradora que
 * supervisa al estudiante durante su estancia formativa. Está vinculado a una
 * {@link Empresa} y tiene un cargo dentro de ella.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Entity
@Table(name = "tutor_empresa")
@PrimaryKeyJoinColumn(name = "id")
public class TutorEmpresa extends Usuario {

	@Column(length = 100)
	private String cargo;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "empresa_id", nullable = false)
	private Empresa empresa;

	public String getCargo() {
		return cargo;
	}

	public void setCargo(String c) {
		this.cargo = c;
	}

	public Empresa getEmpresa() {
		return empresa;
	}

	public void setEmpresa(Empresa e) {
		this.empresa = e;
	}
}
