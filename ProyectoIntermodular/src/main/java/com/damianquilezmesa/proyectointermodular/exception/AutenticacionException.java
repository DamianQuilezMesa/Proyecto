package com.damianquilezmesa.proyectointermodular.exception;

/**
 * Excepción lanzada cuando fallan las credenciales o hay un problema de
 * autenticación (usuario inexistente, contraseña incorrecta, cuenta
 * desactivada, etc.).
 *
 * @author Damian Quilez Mesa
 * @version 1.0
 * @since 2026
 */
public class AutenticacionException extends RuntimeException {

	/** Serial version para {@link java.io.Serializable}. */
	private static final long serialVersionUID = 1L;

	/**
	 * Crea una nueva excepción de autenticación con el mensaje indicado.
	 *
	 * @param mensaje descripción del motivo del fallo
	 */
	public AutenticacionException(String mensaje) {
		super(mensaje);
	}
}
