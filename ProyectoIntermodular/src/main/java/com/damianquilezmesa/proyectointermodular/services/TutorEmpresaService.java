package com.damianquilezmesa.proyectointermodular.services;

import com.damianquilezmesa.proyectointermodular.exception.EntidadNoEncontradaException;
import com.damianquilezmesa.proyectointermodular.exception.ValidacionException;
import com.damianquilezmesa.proyectointermodular.modelo.TutorEmpresa;
import com.damianquilezmesa.proyectointermodular.repositorios.TutorEmpresaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Servicio de gestión de tutores de empresa.
 *
 * <p>
 * Proporciona operaciones para listar, buscar, crear, modificar y eliminar
 * (baja lógica) tutores de empresa, incluyendo filtrado por empresa y
 * validación de datos obligatorios.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Service
public class TutorEmpresaService {

	@Autowired
	private TutorEmpresaRepository repo;

	public List<TutorEmpresa> listarActivos() {
		return repo.findByActivoTrue();
	}

	public List<TutorEmpresa> listarPorEmpresa(Long empId) {
		return repo.findByEmpresaId(empId);
	}

	public List<TutorEmpresa> listarTodos() {
		return repo.findAll();
	}

	public TutorEmpresa buscarPorId(Long id) {
		return repo.findById(id).orElseThrow(
				() -> new EntidadNoEncontradaException("Tutor de empresa con id " + id + " no encontrado."));
	}

	public TutorEmpresa guardar(TutorEmpresa te) {
		if (te.getNombre() == null || te.getNombre().isBlank())
			throw new ValidacionException("El nombre del tutor de empresa es obligatorio.");
		if (te.getEmpresa() == null)
			throw new ValidacionException("Se debe indicar la empresa del tutor.");
		return repo.save(te);
	}

	public void eliminar(Long id) {
		if (!repo.existsById(id))
			throw new EntidadNoEncontradaException("Tutor de empresa con id " + id + " no encontrado.");
		repo.deleteById(id);
	}
}
