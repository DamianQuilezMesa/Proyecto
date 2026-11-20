package com.damianquilezmesa.proyectointermodular.services;

import com.damianquilezmesa.proyectointermodular.exception.EntidadNoEncontradaException;
import com.damianquilezmesa.proyectointermodular.exception.ValidacionException;
import com.damianquilezmesa.proyectointermodular.modelo.FormacionEmpresa;
import com.damianquilezmesa.proyectointermodular.repositorios.FormacionEmpresaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

/**
 * Servicio de gestión de formaciones en empresa.
 *
 * <p>
 * Proporciona operaciones para listar, buscar, crear, modificar y finalizar
 * asignaciones de estudiantes a empresas para la Formación en Empresa,
 * incluyendo validación de datos y fechas.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Service
public class FormacionEmpresaService {

	@Autowired
	private FormacionEmpresaRepository repo;

	public List<FormacionEmpresa> listarActivas() {
		return repo.findByActivaTrue();
	}

	public List<FormacionEmpresa> listarTodas() {
		return repo.findAll();
	}

	public List<FormacionEmpresa> listarPorEstudiante(Long id) {
		return repo.findByEstudianteId(id);
	}

	public List<FormacionEmpresa> listarPorTutorEmpresa(Long id) {
		return repo.findByTutorEmpresaId(id);
	}

	public Optional<FormacionEmpresa> buscarActivaPorEstudiante(Long estudianteId) {
		return repo.findByEstudianteIdAndActivaTrue(estudianteId);
	}

	public FormacionEmpresa buscarPorId(Long id) {
		return repo.findById(id)
				.orElseThrow(() -> new EntidadNoEncontradaException("Formación con id " + id + " no encontrada."));
	}

	public FormacionEmpresa guardar(FormacionEmpresa fe) {
		validar(fe);
		return repo.save(fe);
	}

	public void eliminar(Long id) {
		if (!repo.existsById(id))
			throw new EntidadNoEncontradaException("Formación con id " + id + " no encontrada.");
		repo.deleteById(id);
	}

	private void validar(FormacionEmpresa fe) {
		if (fe.getEstudiante() == null)
			throw new ValidacionException("Se debe indicar el estudiante.");
		if (fe.getEmpresa() == null)
			throw new ValidacionException("Se debe indicar la empresa.");
		if (fe.getTutorEmpresa() == null)
			throw new ValidacionException("Se debe indicar el tutor de empresa.");
		if (fe.getTutorDocente() == null)
			throw new ValidacionException("Se debe indicar el tutor docente.");
		if (fe.getFechaInicio() == null || fe.getFechaFin() == null)
			throw new ValidacionException("Las fechas de inicio y fin son obligatorias.");
		if (fe.getFechaFin().isBefore(fe.getFechaInicio()))
			throw new ValidacionException("La fecha de fin no puede ser anterior a la de inicio.");
	}
}
