package com.damianquilezmesa.proyectointermodular.exception;

/**
 * Excepción lanzada cuando los datos introducidos por el usuario no cumplen las
 * reglas de validación (campos obligatorios vacíos, formato incorrecto, valores
 * fuera de rango, etc.).
 *
 * @author Damian Quilez Mesa
 * @version 1.0
 * @since 2026
 */
public class ValidacionException extends RuntimeException {

	/** Serial version para {@link java.io.Serializable}. */
	private static final long serialVersionUID = 1L;

	/**
	 * Crea una nueva excepción de validación con el mensaje indicado.
	 *
	 * @param mensaje descripción del fallo de validación
	 */
	public ValidacionException(String mensaje) {
		super(mensaje);
	}
}
