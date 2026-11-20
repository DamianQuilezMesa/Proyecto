package com.damianquilezmesa.proyectointermodular.controller;

import com.damianquilezmesa.proyectointermodular.config.StageManager;
import com.damianquilezmesa.proyectointermodular.exception.ValidacionException;
import com.damianquilezmesa.proyectointermodular.modelo.*;
import com.damianquilezmesa.proyectointermodular.services.*;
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

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controlador de la pantalla de Gestión de Formaciones en Empresa.
 *
 * <p>
 * Permite crear, modificar y eliminar asignaciones de estudiantes a empresas y
 * tutores para un periodo formativo concreto. Los combos de empresa,
 * estudiante, tutor de empresa y tutor docente se cargan desde la base de datos
 * al inicializar la vista.
 *
 * @author Damián Quílez Mesa
 * @version 2.0
 * @since 2026
 */
@Controller
public class GestionFormacionesController implements Initializable {

	// Formulario 
	@FXML
	private Label lblId;
	@FXML
	private ComboBox<Estudiante> cbEstudiante;
	@FXML
	private ComboBox<Empresa> cbEmpresa;
	@FXML
	private ComboBox<TutorEmpresa> cbTutorEmpresa;
	@FXML
	private ComboBox<TutorDocente> cbTutorDocente;
	@FXML
	private DatePicker dpInicio;
	@FXML
	private DatePicker dpFin;
	@FXML
	private ComboBox<FormacionEmpresa.Periodo> cbPeriodo;

	//  Tabla 
	@FXML
	private TableView<FormacionEmpresa> tablaFormaciones;
	@FXML
	private TableColumn<FormacionEmpresa, Long> colId;
	@FXML
	private TableColumn<FormacionEmpresa, String> colEstudiante;
	@FXML
	private TableColumn<FormacionEmpresa, String> colEmpresa;
	@FXML
	private TableColumn<FormacionEmpresa, String> colInicio;
	@FXML
	private TableColumn<FormacionEmpresa, String> colFin;

	//  Servicios
	@Autowired
	private FormacionEmpresaService formacionService;
	@Autowired
	private EstudianteService estudianteService;
	@Autowired
	private EmpresaService empresaService;
	@Autowired
	private TutorEmpresaService tutorEmpresaService;
	@Autowired
	private TutorDocenteService tutorDocenteService;
	@Lazy
	@Autowired
	private StageManager stageManager;

	private final ObservableList<FormacionEmpresa> lista = FXCollections.observableArrayList();

	/**
	 * Inicializa la tabla, carga los datos de los combos y registra la ayuda
	 * contextual F1 en la escena.
	 */
	@Override
	public void initialize(URL location, ResourceBundle resources) {
		configurarTabla();
		cargarCombos();
		cargarTabla();
		Platform.runLater(() -> HelpManager.registrar(tablaFormaciones.getScene(), "gestion_formaciones"));
	}

	/**
	 * Configura las columnas de la tabla con sus factorías de valor.
	 */
	private void configurarTabla() {
		colId.setCellValueFactory(new PropertyValueFactory<>("id"));
		colEstudiante.setCellValueFactory(cd -> new SimpleStringProperty(
				cd.getValue().getEstudiante() != null ? cd.getValue().getEstudiante().getNombreCompleto() : ""));
		colEmpresa.setCellValueFactory(cd -> new SimpleStringProperty(
				cd.getValue().getEmpresa() != null ? cd.getValue().getEmpresa().getNombre() : ""));
		colInicio.setCellValueFactory(cd -> new SimpleStringProperty(
				cd.getValue().getFechaInicio() != null ? cd.getValue().getFechaInicio().toString() : ""));
		colFin.setCellValueFactory(cd -> new SimpleStringProperty(
				cd.getValue().getFechaFin() != null ? cd.getValue().getFechaFin().toString() : ""));

		tablaFormaciones.setItems(lista);
		tablaFormaciones.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
			if (sel != null)
				cargarEnFormulario(sel);
		});
	}

	/**
	 * Carga los valores de todos los combos del formulario desde la BD.
	 */
	private void cargarCombos() {
		cbEstudiante.setItems(FXCollections.observableArrayList(estudianteService.listarTodos()));
		cbEmpresa.setItems(FXCollections.observableArrayList(empresaService.listarTodas()));
		cbTutorEmpresa.setItems(FXCollections.observableArrayList(tutorEmpresaService.listarTodos()));
		cbTutorDocente.setItems(FXCollections.observableArrayList(tutorDocenteService.listarTodos()));
		cbPeriodo.setItems(FXCollections.observableArrayList(FormacionEmpresa.Periodo.values()));
		cbPeriodo.setValue(FormacionEmpresa.Periodo.ORDINARIO);
	}

	/**
	 * Recarga todas las formaciones en la tabla desde la base de datos.
	 */
	private void cargarTabla() {
		try {
			lista.setAll(formacionService.listarTodas());
		} catch (Exception e) {
			AlertaUtil.error("Error", "No se pudieron cargar las formaciones: " + e.getMessage());
		}
	}

	/**
	 * Rellena el formulario con los datos de la formación seleccionada en la tabla.
	 *
	 * @param fe formación seleccionada
	 */
	private void cargarEnFormulario(FormacionEmpresa fe) {
		lblId.setText(String.valueOf(fe.getId()));
		cbEstudiante.setValue(fe.getEstudiante());
		cbEmpresa.setValue(fe.getEmpresa());
		cbTutorEmpresa.setValue(fe.getTutorEmpresa());
		cbTutorDocente.setValue(fe.getTutorDocente());
		dpInicio.setValue(fe.getFechaInicio());
		dpFin.setValue(fe.getFechaFin());
		cbPeriodo.setValue(fe.getPeriodo());
	}

	/**
	 * Guarda la formación actual (alta si no tiene ID, modificación en caso
	 * contrario). Valida los campos obligatorios antes de persistir.
	 *
	 * @param event evento de acción del botón Guardar
	 */
	@FXML
	private void guardar(ActionEvent event) {
		try {
			FormacionEmpresa fe = lblId.getText().isBlank() ? new FormacionEmpresa()
					: formacionService.buscarPorId(Long.parseLong(lblId.getText()));
			fe.setEstudiante(cbEstudiante.getValue());
			fe.setEmpresa(cbEmpresa.getValue());
			fe.setTutorEmpresa(cbTutorEmpresa.getValue());
			fe.setTutorDocente(cbTutorDocente.getValue());
			fe.setFechaInicio(dpInicio.getValue());
			fe.setFechaFin(dpFin.getValue());
			fe.setPeriodo(cbPeriodo.getValue());
			formacionService.guardar(fe);
			AlertaUtil.info("Guardado", "Formación guardada correctamente.");
			limpiar(null);
			cargarTabla();
		} catch (ValidacionException ex) {
			AlertaUtil.aviso("Validación", ex.getMessage());
		} catch (Exception ex) {
			AlertaUtil.error("Error", "No se pudo guardar: " + ex.getMessage());
		}
	}

	/**
	 * Elimina la formación seleccionada en la tabla tras solicitar confirmación.
	 *
	 * @param event evento de acción del botón Eliminar
	 */
	@FXML
	private void eliminar(ActionEvent event) {
		FormacionEmpresa sel = tablaFormaciones.getSelectionModel().getSelectedItem();
		if (sel == null) {
			AlertaUtil.aviso("Aviso", "Selecciona una formación.");
			return;
		}
		if (AlertaUtil.confirmar("Confirmar", "¿Eliminar la formación seleccionada?")) {
			try {
				formacionService.eliminar(sel.getId());
				cargarTabla();
				limpiar(null);
			} catch (Exception ex) {
				AlertaUtil.error("Error", "No se pudo eliminar: " + ex.getMessage());
			}
		}
	}

	/**
	 * Limpia todos los campos del formulario y deselecciona la tabla.
	 *
	 * @param e evento de acción (puede ser {@code null} si se llama
	 *          programáticamente)
	 */
	@FXML
	private void limpiar(ActionEvent e) {
		lblId.setText("");
		cbEstudiante.setValue(null);
		cbEmpresa.setValue(null);
		cbTutorEmpresa.setValue(null);
		cbTutorDocente.setValue(null);
		dpInicio.setValue(null);
		dpFin.setValue(null);
		cbPeriodo.setValue(FormacionEmpresa.Periodo.ORDINARIO);
		tablaFormaciones.getSelectionModel().clearSelection();
	}

	/**
	 * Navega al panel principal del usuario activo.
	 *
	 * @param e evento de acción del botón Volver
	 */
	@FXML
	private void volver(ActionEvent e) {
		if (!SesionActual.activa()) {
			stageManager.switchScene(FxmlView.LOGIN);
			return;
		}
		FxmlView dest = SesionActual.getUsuario().getRol() == Usuario.Rol.TUTOR ? FxmlView.PANEL_TUTOR
				: FxmlView.PANEL_ADMIN;
		stageManager.switchScene(dest);
	}

	/**
	 * Abre la ventana de ayuda contextual para esta pantalla.
	 *
	 * @param e evento de acción del botón de ayuda
	 */
	@FXML
	private void mostrarAyuda(ActionEvent e) {
		HelpManager.mostrar("gestion_formaciones");
	}
}
