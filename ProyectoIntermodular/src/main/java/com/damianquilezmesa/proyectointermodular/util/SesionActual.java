package com.damianquilezmesa.proyectointermodular.util;

import com.damianquilezmesa.proyectointermodular.modelo.Usuario;

/**
 * Gestiona la sesión del usuario autenticado.
 *
 * <p>
 * Almacena el {@link Usuario} actualmente logueado para que cualquier
 * controlador pueda acceder a sus datos (nombre, rol, id) sin necesidad de
 * consultar la base de datos de nuevo.
 *
 * @author Damián Quílez Mesa
 * @version 1.1
 * @since 2026
 */
public final class SesionActual {

	private static Usuario usuarioActual = null;

	private SesionActual() {
	}

	/**
	 * Inicia sesión almacenando el usuario autenticado.
	 *
	 * @param u usuario que ha iniciado sesión
	 */
	public static void iniciar(Usuario u) {
		usuarioActual = u;
	}

	/** Cierra la sesión y elimina el usuario almacenado. */
	public static void cerrar() {
		usuarioActual = null;
	}

	/** @return {@code true} si hay una sesión activa */
	public static boolean activa() {
		return usuarioActual != null;
	}

	/**
	 * Devuelve el usuario de la sesión actual.
	 *
	 * @return usuario logueado, o {@code null} si no hay sesión
	 */
	public static Usuario getUsuario() {
		return usuarioActual;
	}
}
