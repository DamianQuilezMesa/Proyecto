package com.damianquilezmesa.proyectointermodular.services;

import com.damianquilezmesa.proyectointermodular.exception.DuplicadoException;
import com.damianquilezmesa.proyectointermodular.exception.EntidadNoEncontradaException;
import com.damianquilezmesa.proyectointermodular.exception.ValidacionException;
import com.damianquilezmesa.proyectointermodular.modelo.FaltaAsistencia;
import com.damianquilezmesa.proyectointermodular.repositorios.FaltaAsistenciaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Servicio de gestión de faltas de asistencia.
 *
 * <p>
 * Proporciona operaciones para registrar, consultar, justificar y eliminar
 * faltas de asistencia de estudiantes durante su Formación en Empresa, con
 * validación de datos y comprobación de duplicados.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Service
public class FaltaAsistenciaService {

	@Autowired
	private FaltaAsistenciaRepository repo;

	public List<FaltaAsistencia> listarPorFormacion(Long formacionId) {
		return repo.findByFormacionId(formacionId);
	}

	public FaltaAsistencia guardar(FaltaAsistencia fa) {
		if (fa.getFormacion() == null)
			throw new ValidacionException("La falta debe estar asociada a una formación.");
		if (fa.getFecha() == null)
			throw new ValidacionException("La fecha de la falta es obligatoria.");
		if (fa.getTipoFalta() == null)
			throw new ValidacionException("El tipo de falta es obligatorio.");
		if (fa.getId() == null && repo.existsByFormacionIdAndFecha(fa.getFormacion().getId(), fa.getFecha()))
			throw new DuplicadoException("Ya existe una falta registrada para esa fecha.");
		return repo.save(fa);
	}

	public void eliminar(Long id) {
		if (!repo.existsById(id))
			throw new EntidadNoEncontradaException("Falta con id " + id + " no encontrada.");
		repo.deleteById(id);
	}
}
