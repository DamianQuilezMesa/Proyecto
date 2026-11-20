package com.damianquilezmesa.proyectointermodular.services;

import com.damianquilezmesa.proyectointermodular.config.AdminProperties;
import com.damianquilezmesa.proyectointermodular.exception.AutenticacionException;
import com.damianquilezmesa.proyectointermodular.exception.ValidacionException;
import com.damianquilezmesa.proyectointermodular.modelo.Usuario;
import com.damianquilezmesa.proyectointermodular.repositorios.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del servicio {@link UsuarioService}.
 *
 * <p>
 * Estas pruebas se corresponden con los casos de prueba <b>CP-01 a CP-06</b>
 * del Plan de Pruebas (Autenticación de usuarios).
 *
 * @author Damián Quílez Mesa
 * @since 2026
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UsuarioService - Autenticación")
class UsuarioServiceTest {

	@Mock
	private UsuarioRepository usuarioRepository;

	@Mock
	private AdminProperties adminProperties;

	@InjectMocks
	private UsuarioService usuarioService;

	private Usuario usuarioBD;

	@BeforeEach
	void setUp() {
		usuarioBD = new Usuario();
		usuarioBD.setId(1L);
		usuarioBD.setNombreUsuario("alumno.1");
		usuarioBD.setPassword("alum123");
		usuarioBD.setNombre("Damián");
		usuarioBD.setApellidos("Quílez Mesa");
		usuarioBD.setEmail("damian@alumnos.es");
		usuarioBD.setRol(Usuario.Rol.ESTUDIANTE);
		usuarioBD.setActivo(true);
	}

	@Test
	@DisplayName("CP-01: Login correcto con credenciales válidas")
	void cp01_autenticar_credencialesValidas_devuelveUsuario() {
		when(adminProperties.getUsername()).thenReturn("admin");
		when(adminProperties.getPassword()).thenReturn("admin");
		when(usuarioRepository.findByNombreUsuario("alumno.1"))
				.thenReturn(Optional.of(usuarioBD));

		Usuario u = usuarioService.autenticar("alumno.1", "alum123");

		assertNotNull(u);
		assertEquals("alumno.1", u.getNombreUsuario());
		assertEquals(Usuario.Rol.ESTUDIANTE, u.getRol());
	}

	@Test
	@DisplayName("CP-02: Login admin por properties (sin BD)")
	void cp02_autenticar_adminPorProperties_devuelveAdminSintetico() {
		when(adminProperties.getUsername()).thenReturn("admin");
		when(adminProperties.getPassword()).thenReturn("admin");
		when(usuarioRepository.findByNombreUsuario("admin")).thenReturn(Optional.empty());

		Usuario u = usuarioService.autenticar("admin", "admin");

		assertNotNull(u);
		assertEquals(Usuario.Rol.ADMIN, u.getRol());
		assertTrue(u.isActivo());
	}

	@Test
	@DisplayName("CP-03: Contraseña incorrecta lanza AutenticacionException")
	void cp03_autenticar_passwordIncorrecto_lanzaExcepcion() {
		when(adminProperties.getUsername()).thenReturn("admin");
		when(adminProperties.getPassword()).thenReturn("admin");
		when(usuarioRepository.findByNombreUsuario("alumno.1"))
				.thenReturn(Optional.of(usuarioBD));

		AutenticacionException ex = assertThrows(AutenticacionException.class,
				() -> usuarioService.autenticar("alumno.1", "passwordIncorrecto"));
		assertTrue(ex.getMessage().toLowerCase().contains("credenciales"));
	}

	@Test
	@DisplayName("CP-04: Usuario inexistente lanza AutenticacionException")
	void cp04_autenticar_usuarioInexistente_lanzaExcepcion() {
		when(adminProperties.getUsername()).thenReturn("admin");
		when(adminProperties.getPassword()).thenReturn("admin");
		when(usuarioRepository.findByNombreUsuario("noexiste"))
				.thenReturn(Optional.empty());

		assertThrows(AutenticacionException.class,
				() -> usuarioService.autenticar("noexiste", "cualquiera"));
	}

	@Test
	@DisplayName("CP-05: Usuario desactivado no puede iniciar sesión")
	void cp05_autenticar_usuarioDesactivado_lanzaExcepcion() {
		usuarioBD.setActivo(false);
		when(adminProperties.getUsername()).thenReturn("admin");
		when(adminProperties.getPassword()).thenReturn("admin");
		when(usuarioRepository.findByNombreUsuario("alumno.1"))
				.thenReturn(Optional.of(usuarioBD));

		AutenticacionException ex = assertThrows(AutenticacionException.class,
				() -> usuarioService.autenticar("alumno.1", "alum123"));
		assertTrue(ex.getMessage().toLowerCase().contains("desactivada"));
	}

	@Test
	@DisplayName("CP-06: Campos vacíos lanzan ValidacionException")
	void cp06_autenticar_camposVacios_lanzaValidacion() {
		assertThrows(ValidacionException.class,
				() -> usuarioService.autenticar("", "alum123"));
		assertThrows(ValidacionException.class,
				() -> usuarioService.autenticar("alumno.1", ""));
		assertThrows(ValidacionException.class,
				() -> usuarioService.autenticar(null, "alum123"));
		assertThrows(ValidacionException.class,
				() -> usuarioService.autenticar("alumno.1", null));
	}
}
