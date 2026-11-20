package com.damianquilezmesa.proyectointermodular.services;

import com.damianquilezmesa.proyectointermodular.exception.DuplicadoException;
import com.damianquilezmesa.proyectointermodular.exception.EntidadNoEncontradaException;
import com.damianquilezmesa.proyectointermodular.exception.ValidacionException;
import com.damianquilezmesa.proyectointermodular.modelo.FaltaAsistencia;
import com.damianquilezmesa.proyectointermodular.modelo.FormacionEmpresa;
import com.damianquilezmesa.proyectointermodular.repositorios.FaltaAsistenciaRepository;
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
 * Pruebas unitarias del servicio {@link FaltaAsistenciaService}.
 *
 * <p>
 * Estas pruebas se corresponden con los casos de prueba <b>CP-24 a CP-28</b>
 * del Plan de Pruebas (Registro de faltas).
 *
 * @author Damián Quílez Mesa
 * @since 2026
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("FaltaAsistenciaService - Registro de faltas")
class FaltaAsistenciaServiceTest {

	@Mock
	private FaltaAsistenciaRepository faltaRepository;

	@InjectMocks
	private FaltaAsistenciaService faltaService;

	private FaltaAsistencia falta;
	private FormacionEmpresa formacion;

	@BeforeEach
	void setUp() {
		formacion = new FormacionEmpresa();
		formacion.setId(1L);

		falta = new FaltaAsistencia();
		falta.setFormacion(formacion);
		falta.setFecha(LocalDate.of(2026, 3, 15));
		falta.setTipoFalta(FaltaAsistencia.TipoFalta.ENFERMEDAD);
		falta.setJustificada(false);
		falta.setObservaciones("Pendiente de justificar");
	}

	@Test
	@DisplayName("CP-24: Registrar falta con datos válidos")
	void cp24_guardar_datosValidos_persisteFalta() {
		when(faltaRepository.existsByFormacionIdAndFecha(1L, LocalDate.of(2026, 3, 15)))
				.thenReturn(false);
		when(faltaRepository.save(any(FaltaAsistencia.class))).thenAnswer(inv -> {
			FaltaAsistencia f = inv.getArgument(0);
			f.setId(50L);
			return f;
		});

		FaltaAsistencia guardada = faltaService.guardar(falta);

		assertNotNull(guardada.getId());
		assertEquals(FaltaAsistencia.TipoFalta.ENFERMEDAD, guardada.getTipoFalta());
	}

	@Test
	@DisplayName("CP-25: Falta sin formación lanza ValidacionException")
	void cp25_guardar_sinFormacion_lanzaValidacion() {
		falta.setFormacion(null);
		ValidacionException ex = assertThrows(ValidacionException.class,
				() -> faltaService.guardar(falta));
		assertTrue(ex.getMessage().toLowerCase().contains("formación"));
	}

	@Test
	@DisplayName("CP-26: Falta sin fecha lanza ValidacionException")
	void cp26_guardar_sinFecha_lanzaValidacion() {
		falta.setFecha(null);
		ValidacionException ex = assertThrows(ValidacionException.class,
				() -> faltaService.guardar(falta));
		assertTrue(ex.getMessage().toLowerCase().contains("fecha"));
	}

	@Test
	@DisplayName("CP-27: Falta duplicada (misma formación y fecha) lanza DuplicadoException")
	void cp27_guardar_faltaDuplicada_lanzaDuplicado() {
		when(faltaRepository.existsByFormacionIdAndFecha(1L, LocalDate.of(2026, 3, 15)))
				.thenReturn(true);

		assertThrows(DuplicadoException.class, () -> faltaService.guardar(falta));
	}

	@Test
	@DisplayName("CP-28: Eliminar falta inexistente lanza EntidadNoEncontradaException")
	void cp28_eliminar_idInexistente_lanzaExcepcion() {
		when(faltaRepository.existsById(99L)).thenReturn(false);
		assertThrows(EntidadNoEncontradaException.class,
				() -> faltaService.eliminar(99L));
	}
}
