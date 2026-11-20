package com.damianquilezmesa.proyectointermodular.util;

import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.web.WebView;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;

/**
 * Gestor del sistema de ayuda contextual (tecla F1).
 *
 * <p>
 * Este componente se encarga de registrar un listener global sobre la escena
 * activa para que, al pulsar la tecla F1, se muestre una ventana modal con la
 * ayuda correspondiente a la pantalla actual.
 *
 * <p>
 * El contenido de la ayuda se almacena como ficheros HTML en la ruta
 * {@code src/main/resources/help/}. Cada vista del aplicativo tiene una clave
 * propia (p.ej. "login", "panel_admin", "gestion_empresas") que se corresponde
 * con el nombre del fichero HTML.
 *
 * <p>
 * Si no existe una ayuda específica para la clave indicada, se carga la página
 * {@code default.html} como fallback, evitando que la aplicación se rompa por
 * la ausencia puntual de contenido.
 *
 * <p>
 * <b>Uso típico desde un controlador JavaFX:</b>
 * 
 * <pre>f
 * &#64;Override
 * public void initialize(URL location, ResourceBundle resources) {
 * 	Platform.runLater(() -&gt; HelpManager.registrar(btnLogin.getScene(), "login"));
 * }
 * </pre>
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026-04
 */
public final class HelpManager {

	/** Carpeta donde se almacenan las páginas HTML de ayuda. */
	private static final String HELP_ROOT = "/help/";

	/** Página por defecto cuando no existe una ayuda específica. */
	private static final String DEFAULT_PAGE = "default.html";

	/** Constructor privado: esta clase es puramente utilitaria. */
	private HelpManager() {
	}

	/**
	 * Registra el atajo F1 sobre una escena JavaFX. Al pulsarse la tecla, se
	 * muestra la ayuda asociada a la clave indicada.
	 *
	 * @param scene      escena sobre la que se registra el listener
	 * @param claveAyuda clave de la página de ayuda (sin extensión)
	 */
	public static void registrar(Scene scene, String claveAyuda) {
		if (scene == null || claveAyuda == null)
			return;
		scene.setOnKeyPressed(ev -> {
			if (ev.getCode() == KeyCode.F1) {
				mostrar(claveAyuda);
				ev.consume();
			}
		});
	}

	/**
	 * Muestra una ventana modal con la ayuda de la clave indicada.
	 *
	 * @param claveAyuda clave de la página de ayuda (sin extensión)
	 */
	public static void mostrar(String claveAyuda) {
		URL url = HelpManager.class.getResource(HELP_ROOT + claveAyuda + ".html");
		if (url == null) {
			url = HelpManager.class.getResource(HELP_ROOT + DEFAULT_PAGE);
		}
		if (url == null) {
			System.err.println("[HelpManager] No se encuentra la ayuda: " + claveAyuda);
			return;
		}

		WebView web = new WebView();
		web.getEngine().load(url.toExternalForm());

		Stage stage = new Stage();
		stage.setTitle("Ayuda - " + claveAyuda);
		stage.initModality(Modality.APPLICATION_MODAL);
		stage.setScene(new Scene(new BorderPane(web), 760, 560));
		stage.show();
	}
}
