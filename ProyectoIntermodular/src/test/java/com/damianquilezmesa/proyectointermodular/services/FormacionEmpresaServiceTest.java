package com.damianquilezmesa.proyectointermodular.services;

import com.damianquilezmesa.proyectointermodular.exception.EntidadNoEncontradaException;
import com.damianquilezmesa.proyectointermodular.exception.ValidacionException;
import com.damianquilezmesa.proyectointermodular.modelo.*;
import com.damianquilezmesa.proyectointermodular.repositorios.FormacionEmpresaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del servicio {@link FormacionEmpresaService}.
 *
 * <p>
 * Estas pruebas se corresponden con los casos de prueba <b>CP-18 a CP-23</b>
 * del Plan de Pruebas (Gestión de Formaciones).
 *
 * @author Damián Quílez Mesa
 * @since 2026
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("FormacionEmpresaService - Gestión de formaciones")
class FormacionEmpresaServiceTest {

	@Mock
	private FormacionEmpresaRepository formacionRepository;

	@InjectMocks
	private FormacionEmpresaService formacionService;

	private FormacionEmpresa formacion;

	@BeforeEach
	void setUp() {
		Estudiante e = new Estudiante();
		e.setId(1L);
		e.setNombre("Damián");
		e.setApellidos("Quílez");

		Empresa emp = new Empresa();
		emp.setId(1L);
		emp.setNombre("ACME");

		TutorEmpresa te = new TutorEmpresa();
		te.setId(2L);
		te.setNombre("Carlos");

		TutorDocente td = new TutorDocente();
		td.setId(3L);
		td.setNombre("Luis");

		formacion = new FormacionEmpresa();
		formacion.setEstudiante(e);
		formacion.setEmpresa(emp);
		formacion.setTutorEmpresa(te);
		formacion.setTutorDocente(td);
		formacion.setFechaInicio(LocalDate.of(2026, 3, 1));
		formacion.setFechaFin(LocalDate.of(2026, 6, 15));
		formacion.setPeriodo(FormacionEmpresa.Periodo.ORDINARIO);
		formacion.setActiva(true);
	}

	@Test
	@DisplayName("CP-18: Alta de formación con datos válidos")
	void cp18_guardar_datosValidos_persisteFormacion() {
		when(formacionRepository.save(any(FormacionEmpresa.class))).thenAnswer(inv -> {
			FormacionEmpresa f = inv.getArgument(0);
			f.setId(100L);
			return f;
		});

		FormacionEmpresa guardada = formacionService.guardar(formacion);

		assertNotNull(guardada.getId());
	}

	@Test
	@DisplayName("CP-19: Formación sin estudiante lanza ValidacionException")
	void cp19_guardar_sinEstudiante_lanzaValidacion() {
		formacion.setEstudiante(null);
		ValidacionException ex = assertThrows(ValidacionException.class,
				() -> formacionService.guardar(formacion));
		assertTrue(ex.getMessage().toLowerCase().contains("estudiante"));
	}

	@Test
	@DisplayName("CP-20: Formación sin empresa lanza ValidacionException")
	void cp20_guardar_sinEmpresa_lanzaValidacion() {
		formacion.setEmpresa(null);
		ValidacionException ex = assertThrows(ValidacionException.class,
				() -> formacionService.guardar(formacion));
		assertTrue(ex.getMessage().toLowerCase().contains("empresa"));
	}

	@Test
	@DisplayName("CP-21: Fecha fin anterior a inicio lanza ValidacionException")
	void cp21_guardar_fechasInvalidas_lanzaValidacion() {
		formacion.setFechaInicio(LocalDate.of(2026, 6, 1));
		formacion.setFechaFin(LocalDate.of(2026, 3, 1));
		ValidacionException ex = assertThrows(ValidacionException.class,
				() -> formacionService.guardar(formacion));
		assertTrue(ex.getMessage().toLowerCase().contains("fecha"));
	}

	@Test
	@DisplayName("CP-22: Formación sin tutor de empresa lanza ValidacionException")
	void cp22_guardar_sinTutorEmpresa_lanzaValidacion() {
		formacion.setTutorEmpresa(null);
		assertThrows(ValidacionException.class,
				() -> formacionService.guardar(formacion));
	}

	@Test
	@DisplayName("CP-23: Eliminar formación inexistente lanza EntidadNoEncontradaException")
	void cp23_eliminar_idInexistente_lanzaExcepcion() {
		when(formacionRepository.existsById(99L)).thenReturn(false);
		assertThrows(EntidadNoEncontradaException.class,
				() -> formacionService.eliminar(99L));
	}
}
