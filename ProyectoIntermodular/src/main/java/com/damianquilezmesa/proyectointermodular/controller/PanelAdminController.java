package com.damianquilezmesa.proyectointermodular.controller;

import com.damianquilezmesa.proyectointermodular.config.StageManager;
import com.damianquilezmesa.proyectointermodular.util.AlertaUtil;
import com.damianquilezmesa.proyectointermodular.util.HelpManager;
import com.damianquilezmesa.proyectointermodular.util.SesionActual;
import com.damianquilezmesa.proyectointermodular.view.FxmlView;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Controller;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controlador del panel principal del Administrador.
 *
 * <p>
 * Muestra el menú de acceso a todas las secciones del sistema y el nombre del
 * usuario autenticado en la cabecera.
 *
 * @author Damián Quílez Mesa
 * @version 2.0
 * @since 2026
 */
@Controller
public class PanelAdminController implements Initializable {

	@FXML
	private Label lblBienvenida;

	@Lazy
	@Autowired
	private StageManager stageManager;

	/**
	 * Inicializa el panel mostrando el saludo personalizado y registrando la ayuda
	 * contextual F1.
	 */
	@Override
	public void initialize(URL location, ResourceBundle resources) {
		if (SesionActual.activa())
			lblBienvenida.setText("Bienvenido/a, " + SesionActual.getUsuario().getNombreCompleto());
		Platform.runLater(() -> HelpManager.registrar(lblBienvenida.getScene(), "panel_admin"));
	}

	/** Navega a la pantalla de gestión de estudiantes. */
	@FXML
	private void irGestionEstudiantes(ActionEvent e) {
		stageManager.switchScene(FxmlView.GESTION_ESTUDIANTES);
	}

	/** Navega a la pantalla de gestión de empresas. */
	@FXML
	private void irGestionEmpresas(ActionEvent e) {
		stageManager.switchScene(FxmlView.GESTION_EMPRESAS);
	}

	/** Navega a la pantalla de gestión de tutores de empresa. */
	@FXML
	private void irGestionTutores(ActionEvent e) {
		stageManager.switchScene(FxmlView.GESTION_TUTORES_EMPRESA);
	}

	/** Navega a la pantalla de gestión de formaciones. */
	@FXML
	private void irGestionFormaciones(ActionEvent e) {
		stageManager.switchScene(FxmlView.GESTION_FORMACIONES);
	}

	/** Navega a la pantalla de gestión de usuarios. */
	@FXML
	private void irGestionUsuarios(ActionEvent e) {
		stageManager.switchScene(FxmlView.GESTION_USUARIOS);
	}

	/** Navega a la pantalla de informes y exportación PDF. */
	@FXML
	private void irInformes(ActionEvent e) {
		stageManager.switchScene(FxmlView.INFORMES);
	}

	/** Abre la ventana de ayuda contextual. */
	@FXML
	private void mostrarAyuda(ActionEvent e) {
		HelpManager.mostrar("panel_admin");
	}

	/**
	 * Cierra la sesión activa tras pedir confirmación y vuelve al login.
	 *
	 * @param e evento de acción del botón Cerrar sesión
	 */
	@FXML
	private void logout(ActionEvent e) {
		if (AlertaUtil.confirmar("Cerrar sesión", "¿Deseas cerrar la sesión actual?")) {
			SesionActual.cerrar();
			stageManager.switchScene(FxmlView.LOGIN);
		}
	}
}
