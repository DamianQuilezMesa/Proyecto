package com.damianquilezmesa.proyectointermodular.services;

import com.damianquilezmesa.proyectointermodular.exception.DuplicadoException;
import com.damianquilezmesa.proyectointermodular.exception.EntidadNoEncontradaException;
import com.damianquilezmesa.proyectointermodular.exception.ValidacionException;
import com.damianquilezmesa.proyectointermodular.modelo.Estudiante;
import com.damianquilezmesa.proyectointermodular.modelo.Usuario;
import com.damianquilezmesa.proyectointermodular.repositorios.EstudianteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del servicio {@link EstudianteService}.
 *
 * <p>
 * Estas pruebas se corresponden con los casos de prueba <b>CP-13 a CP-17</b>
 * del Plan de Pruebas (Gestión de Estudiantes).
 *
 * @author Damián Quílez Mesa
 * @since 2026
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("EstudianteService - Gestión de estudiantes")
class EstudianteServiceTest {

	@Mock
	private EstudianteRepository estudianteRepository;

	@InjectMocks
	private EstudianteService estudianteService;

	private Estudiante estudiante;

	@BeforeEach
	void setUp() {
		estudiante = new Estudiante();
		estudiante.setNombreUsuario("alumno.1");
		estudiante.setPassword("alum123");
		estudiante.setNombre("Damián");
		estudiante.setApellidos("Quílez Mesa");
		estudiante.setEmail("damian@alumnos.es");
		estudiante.setTelefono("985555111");
		estudiante.setRol(Usuario.Rol.ESTUDIANTE);
		estudiante.setActivo(true);
		estudiante.setDni("71234567A");
		estudiante.setFechaNacimiento(LocalDate.of(2003, 4, 12));
	}

	@Test
	@DisplayName("CP-13: Alta de estudiante con datos válidos")
	void cp13_guardar_datosValidos_persisteEstudiante() {
		when(estudianteRepository.existsByDni("71234567A")).thenReturn(false);
		when(estudianteRepository.save(any(Estudiante.class))).thenAnswer(inv -> {
			Estudiante e = inv.getArgument(0);
			e.setId(10L);
			return e;
		});

		Estudiante guardado = estudianteService.guardar(estudiante);

		assertNotNull(guardado.getId());
		assertEquals("71234567A", guardado.getDni());
	}

	@Test
	@DisplayName("CP-14: Alta sin nombre lanza ValidacionException")
	void cp14_guardar_nombreVacio_lanzaValidacion() {
		estudiante.setNombre("");
		ValidacionException ex = assertThrows(ValidacionException.class,
				() -> estudianteService.guardar(estudiante));
		assertTrue(ex.getMessage().toLowerCase().contains("nombre"));
	}

	@Test
	@DisplayName("CP-15: Alta sin email lanza ValidacionException")
	void cp15_guardar_emailVacio_lanzaValidacion() {
		estudiante.setEmail(null);
		ValidacionException ex = assertThrows(ValidacionException.class,
				() -> estudianteService.guardar(estudiante));
		assertTrue(ex.getMessage().toLowerCase().contains("email"));
	}

	@Test
	@DisplayName("CP-16: Alta con DNI duplicado lanza DuplicadoException")
	void cp16_guardar_dniDuplicado_lanzaDuplicado() {
		when(estudianteRepository.existsByDni("71234567A")).thenReturn(true);

		assertThrows(DuplicadoException.class,
				() -> estudianteService.guardar(estudiante));
	}

	@Test
	@DisplayName("CP-17: Eliminar estudiante inexistente lanza EntidadNoEncontradaException")
	void cp17_eliminar_idInexistente_lanzaExcepcion() {
		when(estudianteRepository.existsById(99L)).thenReturn(false);

		assertThrows(EntidadNoEncontradaException.class,
				() -> estudianteService.eliminar(99L));
	}
}
