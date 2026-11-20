package com.damianquilezmesa.proyectointermodular.services;

import com.damianquilezmesa.proyectointermodular.exception.DuplicadoException;
import com.damianquilezmesa.proyectointermodular.exception.EntidadNoEncontradaException;
import com.damianquilezmesa.proyectointermodular.exception.ValidacionException;
import com.damianquilezmesa.proyectointermodular.modelo.Estudiante;
import com.damianquilezmesa.proyectointermodular.repositorios.EstudianteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Servicio de gestión de estudiantes.
 *
 * <p>
 * Proporciona operaciones para listar, buscar, crear, modificar y eliminar
 * (baja lógica) estudiantes del sistema, incluyendo validación de datos y
 * comprobación de duplicados.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Service
public class EstudianteService {

	@Autowired
	private EstudianteRepository repo;

	public List<Estudiante> listarActivos() {
		return repo.findByActivoTrue();
	}

	public List<Estudiante> listarTodos() {
		return repo.findAll();
	}

	public Estudiante buscarPorId(Long id) {
		return repo.findById(id)
				.orElseThrow(() -> new EntidadNoEncontradaException("Estudiante con id " + id + " no encontrado."));
	}

	public Estudiante guardar(Estudiante e) {
		validar(e);
		if (e.getId() == null && e.getDni() != null && repo.existsByDni(e.getDni()))
			throw new DuplicadoException("Ya existe un estudiante con DNI " + e.getDni());
		return repo.save(e);
	}

	public void eliminar(Long id) {
		if (!repo.existsById(id))
			throw new EntidadNoEncontradaException("Estudiante con id " + id + " no encontrado.");
		repo.deleteById(id);
	}

	private void validar(Estudiante e) {
		if (e.getNombre() == null || e.getNombre().isBlank())
			throw new ValidacionException("El nombre del estudiante es obligatorio.");
		if (e.getApellidos() == null || e.getApellidos().isBlank())
			throw new ValidacionException("Los apellidos del estudiante son obligatorios.");
		if (e.getEmail() == null || e.getEmail().isBlank())
			throw new ValidacionException("El email del estudiante es obligatorio.");
		if (e.getNombreUsuario() == null || e.getNombreUsuario().isBlank())
			throw new ValidacionException("El nombre de usuario es obligatorio.");
	}
}
