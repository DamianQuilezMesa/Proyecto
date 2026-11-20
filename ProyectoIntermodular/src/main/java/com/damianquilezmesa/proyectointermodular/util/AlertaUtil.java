package com.damianquilezmesa.proyectointermodular.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import java.util.Optional;

/**
 * Utilidad centralizada para mostrar diálogos estandarizados al usuario.
 *
 * <p>
 * Proporciona cuatro tipos de alertas: {@link #error}, {@link #info},
 * {@link #aviso} y {@link #confirmar}. Todas ocultan el header por defecto para
 * mantener un aspecto visual homogéneo en toda la aplicación y cumplir con la
 * guía de estilos definida para el proyecto.
 *
 * <p>
 * Forma parte del sistema de manejo de excepciones y situaciones anómalas del
 * aplicativo (requisito del Hito 4 del Proyecto Intermodular).
 *
 * @author Damian Quilez Mesa
 * @version 1.0
 * @since 2026
 */
public final class AlertaUtil {

	/** Constructor privado: clase puramente utilitaria, no instanciable. */
	private AlertaUtil() {
	}

	/**
	 * Muestra un diálogo de error modal.
	 *
	 * @param titulo  texto de la barra de título
	 * @param mensaje cuerpo del mensaje a mostrar
	 */
	public static void error(String titulo, String mensaje) {
		Alert a = new Alert(Alert.AlertType.ERROR);
		a.setTitle(titulo);
		a.setHeaderText(null);
		a.setContentText(mensaje);
		a.showAndWait();
	}

	/**
	 * Muestra un diálogo informativo modal (confirmación de acción correcta).
	 *
	 * @param titulo  texto de la barra de título
	 * @param mensaje cuerpo del mensaje a mostrar
	 */
	public static void info(String titulo, String mensaje) {
		Alert a = new Alert(Alert.AlertType.INFORMATION);
		a.setTitle(titulo);
		a.setHeaderText(null);
		a.setContentText(mensaje);
		a.showAndWait();
	}

	/**
	 * Muestra un diálogo de advertencia modal (validaciones, datos incompletos,
	 * etc.).
	 *
	 * @param titulo  texto de la barra de título
	 * @param mensaje cuerpo del mensaje a mostrar
	 */
	public static void aviso(String titulo, String mensaje) {
		Alert a = new Alert(Alert.AlertType.WARNING);
		a.setTitle(titulo);
		a.setHeaderText(null);
		a.setContentText(mensaje);
		a.showAndWait();
	}

	/**
	 * Muestra un diálogo de confirmación con botones Aceptar/Cancelar.
	 *
	 * @param titulo  texto de la barra de título
	 * @param mensaje pregunta o mensaje a confirmar
	 * @return {@code true} si el usuario pulsó Aceptar; {@code false} en caso
	 *         contrario
	 */
	public static boolean confirmar(String titulo, String mensaje) {
		Alert a = new Alert(Alert.AlertType.CONFIRMATION);
		a.setTitle(titulo);
		a.setHeaderText(null);
		a.setContentText(mensaje);
		Optional<ButtonType> result = a.showAndWait();
		return result.isPresent() && result.get() == ButtonType.OK;
	}
}
