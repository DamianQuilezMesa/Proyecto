package com.damianquilezmesa.proyectointermodular.modelo;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entidad JPA que representa un usuario del sistema.
 *
 * <p>
 * Clase base de la jerarquía de usuarios (Estudiante, TutorDocente,
 * TutorEmpresa) mediante herencia JOINED. Contiene credenciales, datos
 * personales, rol y estado de la cuenta.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Entity
@Table(name = "usuario")
@Inheritance(strategy = InheritanceType.JOINED)
public class Usuario {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "nombre_usuario", nullable = false, unique = true, length = 50)
	private String nombreUsuario;

	@Column(nullable = false, length = 255)
	private String password;

	@Column(nullable = false, length = 100)
	private String nombre;

	@Column(nullable = false, length = 150)
	private String apellidos;

	@Column(nullable = false, unique = true, length = 150)
	private String email;

	@Column(length = 20)
	private String telefono;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Rol rol;

	@Column(nullable = false, columnDefinition = "TINYINT(1) DEFAULT 1")
	private boolean activo = true;

	@Column(name = "fecha_creacion")
	private LocalDateTime fechaCreacion = LocalDateTime.now();

	public enum Rol {
		ADMIN, TUTOR, TUTOR_EMPRESA, ESTUDIANTE
	}

	// Getters & Setters
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNombreUsuario() {
		return nombreUsuario;
	}

	public void setNombreUsuario(String n) {
		this.nombreUsuario = n;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String p) {
		this.password = p;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String n) {
		this.nombre = n;
	}

	public String getApellidos() {
		return apellidos;
	}

	public void setApellidos(String a) {
		this.apellidos = a;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String e) {
		this.email = e;
	}

	public String getTelefono() {
		return telefono;
	}

	public void setTelefono(String t) {
		this.telefono = t;
	}

	public Rol getRol() {
		return rol;
	}

	public void setRol(Rol r) {
		this.rol = r;
	}

	public boolean isActivo() {
		return activo;
	}

	public void setActivo(boolean a) {
		this.activo = a;
	}

	public LocalDateTime getFechaCreacion() {
		return fechaCreacion;
	}

	public void setFechaCreacion(LocalDateTime f) {
		this.fechaCreacion = f;
	}

	public String getNombreCompleto() {
		return nombre + " " + apellidos;
	}

	@Override
	public String toString() {
		return nombreUsuario + " (" + rol + ")";
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (!(o instanceof Usuario u))
			return false;
		return Objects.equals(id, u.id);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id);
	}
}
