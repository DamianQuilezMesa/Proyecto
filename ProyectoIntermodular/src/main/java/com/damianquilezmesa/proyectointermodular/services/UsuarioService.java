package com.damianquilezmesa.proyectointermodular.services;

import com.damianquilezmesa.proyectointermodular.config.AdminProperties;
import com.damianquilezmesa.proyectointermodular.exception.AutenticacionException;
import com.damianquilezmesa.proyectointermodular.exception.ValidacionException;
import com.damianquilezmesa.proyectointermodular.modelo.Usuario;
import com.damianquilezmesa.proyectointermodular.repositorios.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Servicio de autenticación de usuarios.
 *
 * <p>
 * Autentica primero contra el usuario administrador definido en
 * {@code application.properties} (acceso de emergencia). Si no coincide, busca
 * en la base de datos por nombre de usuario y compara la contraseña en texto
 * plano (versión inicial; en futuras versiones se usará BCrypt).
 *
 * @author Damián Quílez Mesa
 * @version 1.1
 * @since 2026
 */
@Service
public class UsuarioService {

	@Autowired
	private AdminProperties adminProperties;
	@Autowired
	private UsuarioRepository usuarioRepository;

	/**
	 * Autentica al usuario y devuelve la entidad correspondiente.
	 *
	 * @param username nombre de usuario introducido
	 * @param password contraseña introducida
	 * @return usuario autenticado
	 * @throws ValidacionException    si los campos están vacíos
	 * @throws AutenticacionException si las credenciales no coinciden o la cuenta
	 *                                está desactivada
	 */
	public Usuario autenticar(String username, String password) {
		if (username == null || username.isBlank())
			throw new ValidacionException("El nombre de usuario no puede estar vacío.");
		if (password == null || password.isBlank())
			throw new ValidacionException("La contraseña no puede estar vacía.");

		// Acceso de administrador de aplicación (sin BD)
		if (username.equals(adminProperties.getUsername()) && password.equals(adminProperties.getPassword())) {
			// Construye un usuario admin sintético cuando login es por properties
			Optional<Usuario> adminBD = usuarioRepository.findByNombreUsuario(username);
			if (adminBD.isPresent())
				return verificarActivo(adminBD.get());
			// Fallback: admin ficticio si aún no existe en BD
			Usuario admin = new Usuario();
			admin.setNombreUsuario(username);
			admin.setNombre("Administrador");
			admin.setApellidos("del Sistema");
			admin.setEmail("admin@sistema.es");
			admin.setRol(Usuario.Rol.ADMIN);
			admin.setActivo(true);
			return admin;
		}

		// Autenticación contra la BD
		Usuario u = usuarioRepository.findByNombreUsuario(username)
				.orElseThrow(() -> new AutenticacionException("Credenciales incorrectas."));
		if (!u.isActivo())
			throw new AutenticacionException("La cuenta está desactivada. Contacta con el administrador.");
		if (!password.equals(u.getPassword()))
			throw new AutenticacionException("Credenciales incorrectas.");
		return u;
	}

	private Usuario verificarActivo(Usuario u) {
		if (!u.isActivo())
			throw new AutenticacionException("La cuenta está desactivada.");
		return u;
	}
}
