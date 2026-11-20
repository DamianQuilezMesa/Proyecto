package com.damianquilezmesa.proyectointermodular.modelo;

import jakarta.persistence.*;

/**
 * Entidad JPA que extiende {@link Usuario} para representar a un tutor docente.
 *
 * <p>
 * El tutor docente es el profesor responsable del seguimiento de los
 * estudiantes durante su Formación en Empresa. Está asociado a un grupo y a un
 * curso académico.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Entity
@Table(name = "tutor_docente")
@PrimaryKeyJoinColumn(name = "id")
public class TutorDocente extends Usuario {

	@Column(length = 100)
	private String especialidad;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "grupo_id")
	private Grupo grupo;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "curso_academico_id")
	private CursoAcademico cursoAcademico;

	public String getEspecialidad() {
		return especialidad;
	}

	public void setEspecialidad(String e) {
		this.especialidad = e;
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
