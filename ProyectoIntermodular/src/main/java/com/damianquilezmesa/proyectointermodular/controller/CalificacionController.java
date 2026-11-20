package com.damianquilezmesa.proyectointermodular.controller;

import com.damianquilezmesa.proyectointermodular.config.StageManager;
import com.damianquilezmesa.proyectointermodular.exception.ValidacionException;
import com.damianquilezmesa.proyectointermodular.modelo.FormacionEmpresa;
import com.damianquilezmesa.proyectointermodular.modelo.Usuario;
import com.damianquilezmesa.proyectointermodular.services.FormacionEmpresaService;
import com.damianquilezmesa.proyectointermodular.util.AlertaUtil;
import com.damianquilezmesa.proyectointermodular.util.HelpManager;
import com.damianquilezmesa.proyectointermodular.util.SesionActual;
import com.damianquilezmesa.proyectointermodular.view.FxmlView;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Controller;

import java.math.BigDecimal;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controlador de la pantalla de calificación de estudiantes.
 *
 * <p>
 * Permite al Tutor de Empresa introducir la nota final (0.00–10.00) y
 * observaciones de cierre para cada formación que tutoriza. El Administrador y
 * el Tutor Docente pueden ver y editar todas las formaciones.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Controller
public class CalificacionController implements Initializable {

	// Formulario 
	@FXML
	private ComboBox<FormacionEmpresa> cbFormacion;
	@FXML
	private TextField txtCalificacion;
	@FXML
	private TextArea txtObservaciones;

	// Tabla 
	@FXML
	private TableView<FormacionEmpresa> tablaFormaciones;
	@FXML
	private TableColumn<FormacionEmpresa, String> colEstudiante;
	@FXML
	private TableColumn<FormacionEmpresa, String> colEmpresa;
	@FXML
	private TableColumn<FormacionEmpresa, String> colInicio;
	@FXML
	private TableColumn<FormacionEmpresa, String> colFin;
	@FXML
	private TableColumn<FormacionEmpresa, String> colCalificacion;

	@Autowired
	private FormacionEmpresaService formacionService;
	@Lazy
	@Autowired
	private StageManager stageManager;

	private final ObservableList<FormacionEmpresa> lista = FXCollections.observableArrayList();

	/**
	 * Inicializa la tabla y carga las formaciones visibles según el rol activo.
	 */
	@Override
	public void initialize(URL location, ResourceBundle resources) {
		colEstudiante.setCellValueFactory(cd -> new SimpleStringProperty(
				cd.getValue().getEstudiante() != null ? cd.getValue().getEstudiante().getNombreCompleto() : ""));
		colEmpresa.setCellValueFactory(cd -> new SimpleStringProperty(
				cd.getValue().getEmpresa() != null ? cd.getValue().getEmpresa().getNombre() : ""));
		colInicio.setCellValueFactory(cd -> new SimpleStringProperty(
				cd.getValue().getFechaInicio() != null ? cd.getValue().getFechaInicio().toString() : ""));
		colFin.setCellValueFactory(cd -> new SimpleStringProperty(
				cd.getValue().getFechaFin() != null ? cd.getValue().getFechaFin().toString() : ""));
		colCalificacion.setCellValueFactory(cd -> new SimpleStringProperty(
				cd.getValue().getCalificacion() != null ? cd.getValue().getCalificacion().toPlainString() : "—"));

		tablaFormaciones.setItems(lista);
		tablaFormaciones.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
			if (sel != null)
				cargarEnFormulario(sel);
		});

		cargarFormaciones();
		Platform.runLater(() -> HelpManager.registrar(tablaFormaciones.getScene(), "calificacion"));
	}

	/**
	 * Carga las formaciones en función del rol del usuario activo: el Tutor de
	 * Empresa solo ve las que tutoriza; el resto ve todas.
	 */
	private void cargarFormaciones() {
		try {
			List<FormacionEmpresa> formaciones;
			if (SesionActual.activa() && SesionActual.getUsuario().getRol() == Usuario.Rol.TUTOR_EMPRESA) {
				formaciones = formacionService.listarPorTutorEmpresa(SesionActual.getUsuario().getId());
			} else {
				formaciones = formacionService.listarTodas();
			}
			lista.setAll(formaciones);
			cbFormacion.setItems(FXCollections.observableArrayList(formaciones));
		} catch (Exception e) {
			AlertaUtil.error("Error", "No se pudieron cargar las formaciones: " + e.getMessage());
		}
	}

	/**
	 * Rellena el formulario con los datos de la formación seleccionada.
	 *
	 * @param fe formación seleccionada en la tabla
	 */
	private void cargarEnFormulario(FormacionEmpresa fe) {
		cbFormacion.setValue(fe);
		txtCalificacion.setText(fe.getCalificacion() != null ? fe.getCalificacion().toPlainString() : "");
		txtObservaciones.setText(fe.getObservaciones() != null ? fe.getObservaciones() : "");
	}

	/**
	 * Guarda la calificación y las observaciones de la formación seleccionada.
	 * Valida que la nota esté en el rango 0.00–10.00.
	 *
	 * @param event evento de acción del botón Guardar
	 */
	@FXML
	private void guardar(ActionEvent event) {
		FormacionEmpresa fe = cbFormacion.getValue();
		if (fe == null) {
			AlertaUtil.aviso("Aviso", "Selecciona una formación.");
			return;
		}
		String notaStr = txtCalificacion.getText().trim().replace(",", ".");
		if (notaStr.isEmpty()) {
			AlertaUtil.aviso("Aviso", "Introduce la calificación.");
			return;
		}
		try {
			BigDecimal nota = new BigDecimal(notaStr);
			if (nota.compareTo(BigDecimal.ZERO) < 0 || nota.compareTo(new BigDecimal("10")) > 0)
				throw new ValidacionException("La calificación debe estar entre 0.00 y 10.00.");
			fe.setCalificacion(nota);
			fe.setObservaciones(txtObservaciones.getText().trim());
			formacionService.guardar(fe);
			AlertaUtil.info("Guardado", "Calificación registrada correctamente.");
			cargarFormaciones();
			limpiar(null);
		} catch (NumberFormatException ex) {
			AlertaUtil.aviso("Formato incorrecto", "Introduce un número válido (ej: 7.50).");
		} catch (ValidacionException ex) {
			AlertaUtil.aviso("Validación", ex.getMessage());
		} catch (Exception ex) {
			AlertaUtil.error("Error", "No se pudo guardar: " + ex.getMessage());
		}
	}

	/**
	 * Limpia el formulario y la selección de la tabla.
	 *
	 * @param e evento de acción (puede ser {@code null})
	 */
	@FXML
	private void limpiar(ActionEvent e) {
		cbFormacion.setValue(null);
		txtCalificacion.clear();
		txtObservaciones.clear();
		tablaFormaciones.getSelectionModel().clearSelection();
	}

	/**
	 * Navega al panel del usuario activo.
	 *
	 * @param e evento de acción del botón Volver
	 */
	@FXML
	private void volver(ActionEvent e) {
		if (!SesionActual.activa()) {
			stageManager.switchScene(FxmlView.LOGIN);
			return;
		}
		switch (SesionActual.getUsuario().getRol()) {
		case TUTOR_EMPRESA -> stageManager.switchScene(FxmlView.PANEL_TUTOREMPRESA);
		case TUTOR -> stageManager.switchScene(FxmlView.PANEL_TUTOR);
		default -> stageManager.switchScene(FxmlView.PANEL_ADMIN);
		}
	}

	/** Abre la ventana de ayuda contextual. */
	@FXML
	private void mostrarAyuda(ActionEvent e) {
		HelpManager.mostrar("calificacion");
	}
}
