package com.damianquilezmesa.proyectointermodular.config;

import java.io.IOException;
import java.util.ResourceBundle;

import javafx.stage.Stage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

/**
 * Configuración de beans de la aplicación para la integración Spring + JavaFX.
 *
 * <p>
 * Declara el {@link ResourceBundle} (Bundle.properties) como bean reutilizable
 * por toda la aplicación y el {@link StageManager} con inicialización
 * <i>lazy</i>: el Stage de JavaFX no está disponible hasta que se arranca la
 * propia aplicación JavaFX, por lo que este bean debe crearse tarde, cuando el
 * contexto de Spring ya esté listo.
 *
 * @author Damian Quilez Mesa
 * @version 1.0
 * @since 2026
 */
@Configuration
public class AppJavaConfig {

	@Autowired
	private SpringFXMLLoader springFXMLLoader;

	/**
	 * Bundle de textos de la aplicación (títulos, mensajes).
	 *
	 * @return {@link ResourceBundle} basado en {@code Bundle.properties}
	 */
	@Bean
	public ResourceBundle resourceBundle() {
		return ResourceBundle.getBundle("Bundle");
	}

	/**
	 * Gestor de escenas de la aplicación. Se crea de forma lazy porque depende del
	 * Stage principal que sólo existe tras el arranque JavaFX.
	 *
	 * @param stage stage principal de JavaFX
	 * @return gestor de escenas inicializado
	 * @throws IOException si la carga inicial del FXML falla
	 */
	@Bean
	@Lazy(value = true)
	public StageManager stageManager(Stage stage) throws IOException {
		return new StageManager(springFXMLLoader, stage);
	}
}
