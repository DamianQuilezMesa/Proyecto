package com.damianquilezmesa.proyectointermodular.exception;

/**
 * Excepción lanzada cuando se intenta crear una entidad que viola una
 * restricción de unicidad (por ejemplo, un usuario con un email ya existente,
 * una empresa con un CIF repetido, etc.).
 *
 * @author Damian Quilez Mesa
 * @version 1.0
 * @since 2026
 */
public class DuplicadoException extends RuntimeException {

	/** Serial version para {@link java.io.Serializable}. */
	private static final long serialVersionUID = 1L;

	/**
	 * Crea una nueva excepción de duplicado con el mensaje indicado.
	 *
	 * @param mensaje descripción del conflicto de unicidad
	 */
	public DuplicadoException(String mensaje) {
		super(mensaje);
	}
}
