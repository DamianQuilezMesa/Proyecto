package com.damianquilezmesa.proyectointermodular.services;

import com.damianquilezmesa.proyectointermodular.exception.DuplicadoException;
import com.damianquilezmesa.proyectointermodular.exception.ValidacionException;
import com.damianquilezmesa.proyectointermodular.modelo.ValoracionEmpresa;
import com.damianquilezmesa.proyectointermodular.repositorios.ValoracionEmpresaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Servicio de gestión de valoraciones de empresa.
 *
 * <p>
 * Permite al estudiante crear una valoración anónima de la empresa donde
 * realizó su formación, y al Administrador y Tutor Docente consultar las
 * valoraciones por empresa para detectar tendencias de calidad.
 *
 * <p>
 * Cada formación solo puede tener una valoración; el servicio lanza
 * {@link DuplicadoException} si se intenta crear una segunda.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 * @see ValoracionEmpresa
 */
@Service
public class ValoracionEmpresaService {

	@Autowired
	private ValoracionEmpresaRepository repo;

	/**
	 * Guarda una nueva valoración o actualiza la existente. Si es nueva, valida que
	 * no exista ya una para la misma formación.
	 *
	 * @param v valoración a guardar
	 * @return valoración persistida
	 * @throws ValidacionException si algún campo obligatorio es inválido
	 * @throws DuplicadoException  si ya existe valoración para esa formación
	 */
	public ValoracionEmpresa guardar(ValoracionEmpresa v) {
		validar(v);
		if (v.getId() == null && repo.existsByFormacionId(v.getFormacion().getId()))
			throw new DuplicadoException("Ya has enviado una valoración para esta formación.");
		v.setFechaValoracion(LocalDate.now());
		return repo.save(v);
	}

	/**
	 * Busca la valoración de una formación concreta.
	 *
	 * @param formacionId identificador de la formación
	 * @return valoración si existe
	 */
	public Optional<ValoracionEmpresa> buscarPorFormacion(Long formacionId) {
		return repo.findByFormacionId(formacionId);
	}

	/**
	 * Devuelve todas las valoraciones de las formaciones de una empresa.
	 *
	 * @param empresaId identificador de la empresa
	 * @return lista de valoraciones (puede ser vacía)
	 */
	public List<ValoracionEmpresa> listarPorEmpresa(Long empresaId) {
		return repo.findByEmpresaId(empresaId);
	}

	/**
	 * Devuelve todas las valoraciones del sistema.
	 *
	 * @return lista completa de valoraciones
	 */
	public List<ValoracionEmpresa> listarTodas() {
		return repo.findAll();
	}

	/**
	 * Valida que la valoración tenga todos los campos obligatorios correctos.
	 *
	 * @param v valoración a validar
	 * @throws ValidacionException si algún campo no es válido
	 */
	private void validar(ValoracionEmpresa v) {
		if (v.getFormacion() == null)
			throw new ValidacionException("La valoración debe estar asociada a una formación.");
		if (v.getNotaOrganizacion() < 1 || v.getNotaOrganizacion() > 5)
			throw new ValidacionException("La puntuación de organización debe estar entre 1 y 5.");
		if (v.getNotaAprendizaje() < 1 || v.getNotaAprendizaje() > 5)
			throw new ValidacionException("La puntuación de aprendizaje debe estar entre 1 y 5.");
		if (v.getNotaTrato() < 1 || v.getNotaTrato() > 5)
			throw new ValidacionException("La puntuación de trato debe estar entre 1 y 5.");
		if (v.getNotaSatisfaccion() < 1 || v.getNotaSatisfaccion() > 5)
			throw new ValidacionException("La puntuación de satisfacción debe estar entre 1 y 5.");
	}
}
