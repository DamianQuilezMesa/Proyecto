package com.damianquilezmesa.proyectointermodular.services;

import com.damianquilezmesa.proyectointermodular.exception.DuplicadoException;
import com.damianquilezmesa.proyectointermodular.exception.ValidacionException;
import com.damianquilezmesa.proyectointermodular.modelo.FormacionEmpresa;
import com.damianquilezmesa.proyectointermodular.modelo.ValoracionEmpresa;
import com.damianquilezmesa.proyectointermodular.repositorios.ValoracionEmpresaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias del servicio {@link ValoracionEmpresaService}.
 *
 * <p>
 * Estas pruebas se corresponden con los casos de prueba <b>CP-29 a CP-32</b>
 * del Plan de Pruebas (Valoración de Empresa).
 *
 * @author Damián Quílez Mesa
 * @since 2026
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ValoracionEmpresaService - Valoraciones del estudiante")
class ValoracionEmpresaServiceTest {

	@Mock
	private ValoracionEmpresaRepository valoracionRepository;

	@InjectMocks
	private ValoracionEmpresaService valoracionService;

	private ValoracionEmpresa valoracion;

	@BeforeEach
	void setUp() {
		FormacionEmpresa f = new FormacionEmpresa();
		f.setId(1L);

		valoracion = new ValoracionEmpresa();
		valoracion.setFormacion(f);
		valoracion.setNotaOrganizacion(4);
		valoracion.setNotaAprendizaje(5);
		valoracion.setNotaTrato(5);
		valoracion.setNotaSatisfaccion(4);
		valoracion.setComentario("Muy buena experiencia formativa");
	}

	@Test
	@DisplayName("CP-29: Guardar valoración con datos válidos")
	void cp29_guardar_valoracionValida_persiste() {
		when(valoracionRepository.existsByFormacionId(1L)).thenReturn(false);
		when(valoracionRepository.save(any(ValoracionEmpresa.class))).thenAnswer(inv -> {
			ValoracionEmpresa v = inv.getArgument(0);
			v.setId(1L);
			return v;
		});

		ValoracionEmpresa guardada = valoracionService.guardar(valoracion);

		assertNotNull(guardada.getId());
		assertEquals(4.5, guardada.getMediaTotal(), 0.01);
	}

	@Test
	@DisplayName("CP-30: Valoración con nota fuera de rango (>5) lanza ValidacionException")
	void cp30_guardar_notaFueraDeRango_lanzaValidacion() {
		valoracion.setNotaOrganizacion(6);
		assertThrows(ValidacionException.class,
				() -> valoracionService.guardar(valoracion));
	}

	@Test
	@DisplayName("CP-31: Valoración con nota negativa lanza ValidacionException")
	void cp31_guardar_notaNegativa_lanzaValidacion() {
		valoracion.setNotaTrato(0);
		assertThrows(ValidacionException.class,
				() -> valoracionService.guardar(valoracion));
	}

	@Test
	@DisplayName("CP-32: Segunda valoración para misma formación lanza DuplicadoException")
	void cp32_guardar_segundaValoracion_lanzaDuplicado() {
		when(valoracionRepository.existsByFormacionId(1L)).thenReturn(true);

		assertThrows(DuplicadoException.class,
				() -> valoracionService.guardar(valoracion));
	}
}
