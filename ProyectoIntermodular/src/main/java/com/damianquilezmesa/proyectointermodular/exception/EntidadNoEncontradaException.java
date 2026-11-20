package com.damianquilezmesa.proyectointermodular.exception;

/**
 * Excepción lanzada cuando se intenta acceder, modificar o eliminar una entidad
 * que no existe en la base de datos.
 *
 * @author Damian Quilez Mesa
 * @version 1.0
 * @since 2026
 */
public class EntidadNoEncontradaException extends RuntimeException {

	/** Serial version para {@link java.io.Serializable}. */
	private static final long serialVersionUID = 1L;

	/**
	 * Crea una nueva excepción con el mensaje indicado.
	 *
	 * @param mensaje descripción de la entidad buscada
	 */
	public EntidadNoEncontradaException(String mensaje) {
		super(mensaje);
	}
}
