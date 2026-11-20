package com.damianquilezmesa.proyectointermodular.services;

import com.damianquilezmesa.proyectointermodular.exception.EntidadNoEncontradaException;
import com.damianquilezmesa.proyectointermodular.modelo.TutorDocente;
import com.damianquilezmesa.proyectointermodular.repositorios.TutorDocenteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Servicio de gestión de tutores docentes.
 *
 * <p>
 * Proporciona operaciones para listar y buscar tutores docentes del sistema.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Service
public class TutorDocenteService {
	@Autowired
	private TutorDocenteRepository repo;

	public List<TutorDocente> listarActivos() {
		return repo.findByActivoTrue();
	}

	public List<TutorDocente> listarTodos() {
		return repo.findAll();
	}

	public TutorDocente buscarPorId(Long id) {
		return repo.findById(id)
				.orElseThrow(() -> new EntidadNoEncontradaException("Tutor docente con id " + id + " no encontrado."));
	}
}
