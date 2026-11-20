package com.damianquilezmesa.proyectointermodular.controller;

import com.damianquilezmesa.proyectointermodular.config.StageManager;
import com.damianquilezmesa.proyectointermodular.modelo.FormacionEmpresa;
import com.damianquilezmesa.proyectointermodular.services.FormacionEmpresaService;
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
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controlador del panel principal del Estudiante.
 *
 * <p>
 * Muestra todos los datos de la formación en empresa activa: empresa, dirección
 * de la empresa, tutores con sus emails, fechas de inicio y fin, período y
 * calificación (si ya está registrada). También da acceso a las faltas de
 * asistencia y a la edición del perfil.
 *
 * @author Damián Quílez Mesa
 * @version 2.0
 * @since 2026
 */
@Controller
public class PanelEstudianteController implements Initializable {

	@FXML
	private Label lblBienvenida;
	@FXML
	private Label lblEmpresa;
	@FXML
	private Label lblDireccionEmpresa;
	@FXML
	private Label lblTutorEmpresa;
	@FXML
	private Label lblEmailTutorEmpresa;
	@FXML
	private Label lblTutorDocente;
	@FXML
	private Label lblEmailTutorDocente;
	@FXML
	private Label lblFechaInicio;
	@FXML
	private Label lblFechaFin;
	@FXML
	private Label lblFechas;
	@FXML
	private Label lblCalificacion;

	@Lazy
	@Autowired
	private StageManager stageManager;
	@Autowired
	private FormacionEmpresaService formacionService;

	/**
	 * Inicializa el panel cargando todos los datos de la formación activa del
	 * estudiante logueado.
	 */
	@Override
	public void initialize(URL location, ResourceBundle resources) {
		if (!SesionActual.activa()) {
			lblEmpresa.setText("Sin sesión activa");
			return;
		}
		lblBienvenida.setText("Bienvenido/a, " + SesionActual.getUsuario().getNombreCompleto());
		try {
			Long idEstudiante = SesionActual.getUsuario().getId();
			Optional<FormacionEmpresa> formOpt = formacionService.buscarActivaPorEstudiante(idEstudiante);
			if (formOpt.isPresent()) {
				FormacionEmpresa fe = formOpt.get();
				lblEmpresa.setText(fe.getEmpresa().getNombre());
				lblDireccionEmpresa
						.setText(fe.getEmpresa().getDireccion() != null ? fe.getEmpresa().getDireccion() : "—");
				lblTutorEmpresa.setText(fe.getTutorEmpresa().getNombreCompleto());
				lblEmailTutorEmpresa.setText(fe.getTutorEmpresa().getEmail());
				lblTutorDocente.setText(fe.getTutorDocente().getNombreCompleto());
				lblEmailTutorDocente.setText(fe.getTutorDocente().getEmail());
				lblFechaInicio.setText(fe.getFechaInicio() != null ? fe.getFechaInicio().toString() : "—");
				lblFechaFin.setText(fe.getFechaFin() != null ? fe.getFechaFin().toString() : "—");
				lblFechas.setText(fe.getPeriodo() != null ? fe.getPeriodo().name() : "—");
				lblCalificacion
						.setText(fe.getCalificacion() != null ? fe.getCalificacion().toPlainString() : "Pendiente");
			} else {
				ponerGuiones();
			}
		} catch (Exception ex) {
			AlertaUtil.aviso("Aviso", "No se pudo cargar la información de la formación.");
		}
		Platform.runLater(() -> HelpManager.registrar(lblBienvenida.getScene(), "panel_estudiante"));
	}

	/**
	 * Establece guiones en todos los campos de formación cuando no hay asignación
	 * activa.
	 */
	private void ponerGuiones() {
		lblEmpresa.setText("Sin asignación activa");
		lblDireccionEmpresa.setText("—");
		lblTutorEmpresa.setText("—");
		lblEmailTutorEmpresa.setText("—");
		lblTutorDocente.setText("—");
		lblEmailTutorDocente.setText("—");
		lblFechaInicio.setText("—");
		lblFechaFin.setText("—");
		lblFechas.setText("—");
		lblCalificacion.setText("—");
	}

	/** Navega a la pantalla de consulta de faltas de asistencia. */
	@FXML
	private void irMisFaltas(ActionEvent e) {
		stageManager.switchScene(FxmlView.REGISTRO_FALTAS);
	}

	/** Navega a la pantalla de valoración de la empresa. */
	@FXML
	private void irValoracion(ActionEvent e) {
		stageManager.switchScene(FxmlView.VALORACION);
	}

	/** Navega a la pantalla de edición del perfil propio. */
	@FXML
	private void irMiPerfil(ActionEvent e) {
		stageManager.switchScene(FxmlView.MI_PERFIL);
	}

	/** Abre la ventana de ayuda contextual. */
	@FXML
	private void mostrarAyuda(ActionEvent e) {
		HelpManager.mostrar("panel_estudiante");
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
