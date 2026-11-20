package com.damianquilezmesa.proyectointermodular;

import com.damianquilezmesa.proyectointermodular.config.StageManager;
import com.damianquilezmesa.proyectointermodular.view.FxmlView;
import javafx.application.Application;
import javafx.stage.Stage;
import com.damianquilezmesa.proyectointermodular.config.AdminProperties;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Punto de entrada de la aplicación Spring Boot + JavaFX.
 *
 * <p>
 * Arranca primero el contexto de Spring en {@link #init()}, para que todos los
 * beans (servicios, repositorios, conexión a BD) estén listos antes de crear la
 * primera escena de JavaFX en {@link #start(Stage)}.
 *
 * @author Damian Quilez Mesa
 * @version 1.0
 * @since 2026
 */
@SpringBootApplication
@EnableConfigurationProperties(AdminProperties.class)
public class ProyectoIntermodularDamianApplication extends Application {

	/** Contexto de Spring arrancado en init(). */
	protected ConfigurableApplicationContext springContext;

	/** Gestor de escenas obtenido del contexto de Spring. */
	protected StageManager stageManager;

	/**
	 * Inicializa el contexto de Spring antes de crear la escena JavaFX.
	 *
	 * @throws Exception si el arranque de Spring falla
	 */
	@Override
	public void init() throws Exception {
		springContext = springBootApplicationContext();
	}

	/**
	 * Punto de entrada estándar de Java. Delega en
	 * {@link Application#launch(String...)}.
	 *
	 * @param args argumentos de línea de comandos
	 */
	public static void main(final String[] args) {
		Application.launch(args);
	}

	/**
	 * Llamado por JavaFX tras {@link #init()}. Obtiene el {@link StageManager} del
	 * contexto y muestra la escena inicial.
	 *
	 * @param primaryStage stage principal facilitado por JavaFX
	 */
	@Override
	public void start(Stage primaryStage) {
		stageManager = springContext.getBean(StageManager.class, primaryStage);
		displayInitialScene();
	}

	/** Cierra el contexto de Spring al detener JavaFX. */
	@Override
	public void stop() {
		if (springContext != null)
			springContext.close();
	}

	/** Vista que se muestra al arrancar. Puede redefinirse en tests. */
	protected void displayInitialScene() {
		stageManager.switchScene(FxmlView.LOGIN);
	}

	/** Crea el contexto de Spring Boot pasándole los argumentos de JavaFX. */
	private ConfigurableApplicationContext springBootApplicationContext() {
		SpringApplicationBuilder builder = new SpringApplicationBuilder(ProyectoIntermodularDamianApplication.class);
		String[] args = getParameters().getRaw().toArray(new String[0]);
		return builder.run(args);
	}
}
