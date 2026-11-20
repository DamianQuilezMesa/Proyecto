package com.damianquilezmesa.proyectointermodular.modelo;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Entidad JPA que extiende {@link Usuario} para representar a un estudiante del
 * programa de Formación en Empresa.
 *
 * <p>
 * Añade DNI, fecha de nacimiento, grupo y curso académico.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Entity
@Table(name = "estudiante")
@PrimaryKeyJoinColumn(name = "id")
public class Estudiante extends Usuario {

	@Column(length = 20, unique = true)
	private String dni;

	@Column(name = "fecha_nacimiento")
	private LocalDate fechaNacimiento;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "grupo_id")
	private Grupo grupo;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "curso_academico_id")
	private CursoAcademico cursoAcademico;

	public String getDni() {
		return dni;
	}

	public void setDni(String d) {
		this.dni = d;
	}

	public LocalDate getFechaNacimiento() {
		return fechaNacimiento;
	}

	public void setFechaNacimiento(LocalDate f) {
		this.fechaNacimiento = f;
	}

	public Grupo getGrupo() {
		return grupo;
	}

	public void setGrupo(Grupo g) {
		this.grupo = g;
	}

	public CursoAcademico getCursoAcademico() {
		return cursoAcademico;
	}

	public void setCursoAcademico(CursoAcademico c) {
		this.cursoAcademico = c;
	}
}
