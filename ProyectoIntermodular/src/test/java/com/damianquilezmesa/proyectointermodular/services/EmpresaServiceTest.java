package com.damianquilezmesa.proyectointermodular.services;

import com.damianquilezmesa.proyectointermodular.exception.DuplicadoException;
import com.damianquilezmesa.proyectointermodular.exception.EntidadNoEncontradaException;
import com.damianquilezmesa.proyectointermodular.exception.ValidacionException;
import com.damianquilezmesa.proyectointermodular.modelo.Empresa;
import com.damianquilezmesa.proyectointermodular.repositorios.EmpresaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del servicio {@link EmpresaService}.
 *
 * <p>
 * Estas pruebas se corresponden con los casos de prueba <b>CP-07 a CP-12</b>
 * del Plan de Pruebas (Gestión de Empresas).
 *
 * @author Damián Quílez Mesa
 * @since 2026
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("EmpresaService - Gestión de empresas")
class EmpresaServiceTest {

	@Mock
	private EmpresaRepository empresaRepository;

	@InjectMocks
	private EmpresaService empresaService;

	private Empresa empresa;

	@BeforeEach
	void setUp() {
		empresa = new Empresa();
		empresa.setNombre("ACME Software S.L.");
		empresa.setCif("B11111111");
		empresa.setDireccion("C/ Ejemplo 1, Gijón");
		empresa.setTelefono("985111222");
		empresa.setEmail("rrhh@acme.es");
		empresa.setSector("Desarrollo Software");
		empresa.setActiva(true);
	}

	@Test
	@DisplayName("CP-07: Alta de empresa con datos válidos")
	void cp07_guardar_datosValidos_persisteEmpresa() {
		when(empresaRepository.existsByCif("B11111111")).thenReturn(false);
		when(empresaRepository.save(any(Empresa.class))).thenAnswer(inv -> {
			Empresa e = inv.getArgument(0);
			e.setId(1L);
			return e;
		});

		Empresa guardada = empresaService.guardar(empresa);

		assertNotNull(guardada);
		assertEquals(1L, guardada.getId());
		assertEquals("ACME Software S.L.", guardada.getNombre());
		verify(empresaRepository).save(empresa);
	}

	@Test
	@DisplayName("CP-08: Alta de empresa sin nombre lanza ValidacionException")
	void cp08_guardar_nombreVacio_lanzaValidacion() {
		empresa.setNombre("");
		ValidacionException ex = assertThrows(ValidacionException.class,
				() -> empresaService.guardar(empresa));
		assertTrue(ex.getMessage().toLowerCase().contains("nombre"));
	}

	@Test
	@DisplayName("CP-09: Alta de empresa sin CIF lanza ValidacionException")
	void cp09_guardar_cifVacio_lanzaValidacion() {
		empresa.setCif(null);
		ValidacionException ex = assertThrows(ValidacionException.class,
				() -> empresaService.guardar(empresa));
		assertTrue(ex.getMessage().toLowerCase().contains("cif"));
	}

	@Test
	@DisplayName("CP-10: Alta con CIF duplicado lanza DuplicadoException")
	void cp10_guardar_cifDuplicado_lanzaDuplicado() {
		when(empresaRepository.existsByCif("B11111111")).thenReturn(true);

		DuplicadoException ex = assertThrows(DuplicadoException.class,
				() -> empresaService.guardar(empresa));
		assertTrue(ex.getMessage().contains("B11111111"));
	}

	@Test
	@DisplayName("CP-11: Buscar empresa inexistente lanza EntidadNoEncontradaException")
	void cp11_buscarPorId_empresaInexistente_lanzaExcepcion() {
		when(empresaRepository.findById(99L)).thenReturn(Optional.empty());

		assertThrows(EntidadNoEncontradaException.class,
				() -> empresaService.buscarPorId(99L));
	}

	@Test
	@DisplayName("CP-12: Listar empresas activas devuelve solo las activas")
	void cp12_listarActivas_devuelveSoloActivas() {
		Empresa e2 = new Empresa();
		e2.setNombre("GlobalTec");
		e2.setCif("A22222222");
		e2.setActiva(true);

		List<Empresa> lista = Arrays.asList(empresa, e2);
		when(empresaRepository.findByActivaTrue()).thenReturn(lista);

		List<Empresa> result = empresaService.listarActivas();

		assertEquals(2, result.size());
		assertTrue(result.stream().allMatch(Empresa::isActiva));
	}
}
