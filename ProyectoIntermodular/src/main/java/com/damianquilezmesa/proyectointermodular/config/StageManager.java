package com.damianquilezmesa.proyectointermodular.config;

import com.damianquilezmesa.proyectointermodular.util.HelpManager;
import com.damianquilezmesa.proyectointermodular.view.FxmlView;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.util.Objects;

/**
 * Gestor centralizado de las escenas de la aplicación sobre el {@link Stage}
 * principal de JavaFX.
 *
 * <p>
 * Encapsula el cambio de vista a partir de una entrada del enum
 * {@link FxmlView}, carga el FXML correspondiente mediante
 * {@link SpringFXMLLoader} (que delega en Spring la creación de los
 * controladores), ajusta título y tamaño de la ventana y, adicionalmente,
 * registra automáticamente el atajo de teclado F1 sobre la escena para mostrar
 * la ayuda contextual asociada a cada vista.
 *
 * @author Damian Quilez Mesa
 * @version 1.1
 * @since 2026
 */
public class StageManager {

	private static final Logger LOG = LoggerFactory.getLogger(StageManager.class);

	private final Stage primaryStage;
	private final SpringFXMLLoader springFXMLLoader;

	/**
	 * @param springFXMLLoader cargador de FXML integrado con Spring
	 * @param stage            escenario principal de la aplicación JavaFX
	 */
	public StageManager(SpringFXMLLoader springFXMLLoader, Stage stage) {
		this.springFXMLLoader = springFXMLLoader;
		this.primaryStage = stage;
		cargarIconoApp();
	}

	/** Carga el icono de la aplicación en la barra de título y la barra de tareas. */
	private void cargarIconoApp() {
		try (InputStream is = getClass().getResourceAsStream("/images/app-icon.png")) {
			if (is != null) {
				primaryStage.getIcons().add(new Image(is));
			} else {
				LOG.warn("No se encontró /images/app-icon.png en el classpath");
			}
		} catch (Exception ex) {
			LOG.warn("No se pudo cargar el icono de la aplicación", ex);
		}
	}

	/**
	 * Cambia la escena actual por la vista indicada.
	 *
	 * @param view entrada de {@link FxmlView} a cargar
	 */
	public void switchScene(final FxmlView view) {
		Parent root = loadViewNodeHierarchy(view.getFxmlFile());
		show(root, view.getTitle());
		// Registro automático de la ayuda F1
		if (primaryStage.getScene() != null) {
			HelpManager.registrar(primaryStage.getScene(), view.getHelpKey());
		}
	}

	/**
	 * Muestra el nodo raíz indicado en el stage principal con el título dado.
	 *
	 * <p>
	 * El tamaño de la ventana se ajusta al prefWidth/prefHeight definido en el FXML
	 * y queda fijado: el usuario no puede redimensionarla.
	 *
	 * @param rootNode nodo raíz de la vista a mostrar
	 * @param title    título a mostrar en la barra de la ventana
	 */
	private void show(final Parent rootNode, String title) {
		Scene scene = prepareScene(rootNode);
		primaryStage.setTitle(title);
		primaryStage.setScene(scene);
		primaryStage.sizeToScene();
		// Tamaño fijo: no se puede redimensionar
		primaryStage.setResizable(false);
		primaryStage.centerOnScreen();
		try {
			primaryStage.show();
		} catch (Exception ex) {
			logAndExit("No se pudo mostrar la escena '" + title + "'", ex);
		}
	}

	/** Reutiliza la escena existente si la hay, sólo cambia su root. */
	private Scene prepareScene(Parent rootNode) {
		Scene scene = primaryStage.getScene();
		if (scene == null)
			scene = new Scene(rootNode);
		scene.setRoot(rootNode);
		return scene;
	}

	/**
	 * Carga la jerarquía de nodos del FXML indicado.
	 *
	 * @param fxmlFilePath ruta del FXML en el classpath
	 * @return nodo raíz cargado, nunca {@code null}
	 */
	private Parent loadViewNodeHierarchy(String fxmlFilePath) {
		Parent rootNode = null;
		try {
			rootNode = springFXMLLoader.load(fxmlFilePath);
			Objects.requireNonNull(rootNode, "El nodo raíz del FXML no puede ser null");
		} catch (Exception ex) {
			logAndExit("No se pudo cargar el FXML '" + fxmlFilePath + "'", ex);
		}
		return rootNode;
	}

	private void logAndExit(String errorMsg, Exception ex) {
		LOG.error(errorMsg, ex);
		Platform.exit();
	}
}
