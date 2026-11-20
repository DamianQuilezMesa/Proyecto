package com.damianquilezmesa.proyectointermodular.config;

import java.io.IOException;
import java.util.ResourceBundle;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

/**
 * Carga jerarquías FXML registrando Spring como ControllerFactory.
 *
 * <p>
 * Esto permite que los controladores de JavaFX sean beans gestionados por
 * Spring, de forma que la inyección de dependencias ({@code @Autowired})
 * funcione con normalidad dentro de los controladores de vista.
 *
 * @author Damian Quilez Mesa
 * @version 1.0
 * @since 2026
 */
@Component
public class SpringFXMLLoader {

	private final ResourceBundle resourceBundle;
	private final ApplicationContext context;

	/**
	 * @param context        contexto de Spring, usado como fábrica de controladores
	 * @param resourceBundle bundle de textos inyectado automáticamente a los FXML
	 */
	@Autowired
	public SpringFXMLLoader(ApplicationContext context, ResourceBundle resourceBundle) {
		this.resourceBundle = resourceBundle;
		this.context = context;
	}

	/**
	 * Carga un fichero FXML desde el classpath.
	 *
	 * @param fxmlPath ruta absoluta al FXML dentro de resources (p.ej.
	 *                 "/fxml/Login.fxml")
	 * @return nodo raíz de la jerarquía cargada
	 * @throws IOException si ocurre un error al leer el FXML
	 */
	public Parent load(String fxmlPath) throws IOException {
		FXMLLoader loader = new FXMLLoader();
		loader.setControllerFactory(context::getBean);
		loader.setResources(resourceBundle);
		loader.setLocation(getClass().getResource(fxmlPath));
		return loader.load();
	}
}
