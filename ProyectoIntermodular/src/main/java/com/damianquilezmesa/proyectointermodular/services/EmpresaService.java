package com.damianquilezmesa.proyectointermodular.services;

import com.damianquilezmesa.proyectointermodular.exception.DuplicadoException;
import com.damianquilezmesa.proyectointermodular.exception.EntidadNoEncontradaException;
import com.damianquilezmesa.proyectointermodular.exception.ValidacionException;
import com.damianquilezmesa.proyectointermodular.modelo.Empresa;
import com.damianquilezmesa.proyectointermodular.repositorios.EmpresaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Servicio de gestión de empresas colaboradoras.
 *
 * <p>
 * Proporciona operaciones para listar, buscar, crear, modificar y eliminar
 * (baja lógica) empresas, con validación de campos obligatorios y comprobación
 * de unicidad de CIF.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Service
public class EmpresaService {

	@Autowired
	private EmpresaRepository repo;

	public List<Empresa> listarActivas() {
		return repo.findByActivaTrue();
	}

	public List<Empresa> listarTodas() {
		return repo.findAll();
	}

	public Empresa buscarPorId(Long id) {
		return repo.findById(id)
				.orElseThrow(() -> new EntidadNoEncontradaException("Empresa con id " + id + " no encontrada."));
	}

	public Empresa guardar(Empresa emp) {
		validar(emp);
		if (emp.getId() == null && repo.existsByCif(emp.getCif()))
			throw new DuplicadoException("Ya existe una empresa con CIF " + emp.getCif());
		return repo.save(emp);
	}

	public void eliminar(Long id) {
		if (!repo.existsById(id))
			throw new EntidadNoEncontradaException("Empresa con id " + id + " no encontrada.");
		repo.deleteById(id);
	}

	private void validar(Empresa e) {
		if (e.getNombre() == null || e.getNombre().isBlank())
			throw new ValidacionException("El nombre de la empresa es obligatorio.");
		if (e.getCif() == null || e.getCif().isBlank())
			throw new ValidacionException("El CIF de la empresa es obligatorio.");
	}
}
