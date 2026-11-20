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
 * Controlador del panel principal del Tutor de Empresa.
 *
 * <p>
 * Permite acceder al registro de faltas, calificación de estudiantes, consulta
 * de formaciones activas y edición del propio perfil.
 *
 * @author Damián Quílez Mesa
 * @version 2.0
 * @since 2026
 */
@Controller
public class PanelTutorEmpresaController implements Initializable {

	@FXML
	private Label lblBienvenida;
	@Lazy
	@Autowired
	private StageManager stageManager;

	/** Inicializa el panel con el saludo personalizado y registra F1. */
	@Override
	public void initialize(URL location, ResourceBundle resources) {
		if (SesionActual.activa())
			lblBienvenida.setText("Bienvenido/a, " + SesionActual.getUsuario().getNombreCompleto());
		Platform.runLater(() -> HelpManager.registrar(lblBienvenida.getScene(), "panel_tutor_empresa"));
	}

	/** Navega a la pantalla de registro de faltas de asistencia. */
	@FXML
	private void irRegistroFaltas(ActionEvent e) {
		stageManager.switchScene(FxmlView.REGISTRO_FALTAS);
	}

	/** Navega a la pantalla de calificación de estudiantes. */
	@FXML
	private void irCalificacion(ActionEvent e) {
		stageManager.switchScene(FxmlView.CALIFICACION);
	}

	/** Navega a la pantalla de consulta de formaciones. */
	@FXML
	private void irGestionFormaciones(ActionEvent e) {
		stageManager.switchScene(FxmlView.GESTION_FORMACIONES);
	}

	/** Navega a la pantalla de informes y exportación PDF. */
	@FXML
	private void irInformes(ActionEvent e) {
		stageManager.switchScene(FxmlView.INFORMES);
	}

	/** Navega a la pantalla de edición del perfil propio. */
	@FXML
	private void irMiPerfil(ActionEvent e) {
		stageManager.switchScene(FxmlView.MI_PERFIL);
	}

	/** Abre la ventana de ayuda contextual. */
	@FXML
	private void mostrarAyuda(ActionEvent e) {
		HelpManager.mostrar("panel_tutor_empresa");
	}

	/**
	 * Cierra la sesión activa tras pedir confirmación.
	 *
	 * @param e evento de acción
	 */
	@FXML
	private void logout(ActionEvent e) {
		if (AlertaUtil.confirmar("Cerrar sesión", "¿Deseas cerrar la sesión actual?")) {
			SesionActual.cerrar();
			stageManager.switchScene(FxmlView.LOGIN);
		}
	}
}
