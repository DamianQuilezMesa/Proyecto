package com.damianquilezmesa.proyectointermodular.controller;

import com.damianquilezmesa.proyectointermodular.config.StageManager;
import com.damianquilezmesa.proyectointermodular.exception.DuplicadoException;
import com.damianquilezmesa.proyectointermodular.exception.ValidacionException;
import com.damianquilezmesa.proyectointermodular.modelo.Estudiante;
import com.damianquilezmesa.proyectointermodular.modelo.Usuario;
import com.damianquilezmesa.proyectointermodular.services.EstudianteService;
import com.damianquilezmesa.proyectointermodular.util.AlertaUtil;
import com.damianquilezmesa.proyectointermodular.util.HelpManager;
import com.damianquilezmesa.proyectointermodular.util.SesionActual;
import com.damianquilezmesa.proyectointermodular.view.FxmlView;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import com.damianqm.tarea3adt.componentes.CampoPassword;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Controller;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controlador de la pantalla de Gestión de Estudiantes.
 *
 * <p>
 * Permite al Administrador y al Tutor Docente listar, crear, modificar y
 * eliminar estudiantes del sistema.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Controller
public class GestionEstudiantesController implements Initializable {

	@FXML
	private Label lblId;
	@FXML
	private TextField txtNombre;
	@FXML
	private TextField txtApellidos;
	@FXML
	private TextField txtEmail;
	@FXML
	private TextField txtUsuario;
	@FXML
	private CampoPassword txtPassword;
	@FXML
	private TextField txtDni;
	@FXML
	private DatePicker dpFechaNac;

	@FXML
	private TableView<Estudiante> tablaEstudiantes;
	@FXML
	private TableColumn<Estudiante, Long> colId;
	@FXML
	private TableColumn<Estudiante, String> colNombre;
	@FXML
	private TableColumn<Estudiante, String> colApellidos;
	@FXML
	private TableColumn<Estudiante, String> colEmail;
	@FXML
	private TableColumn<Estudiante, String> colDni;

	@Autowired
	private EstudianteService estudianteService;
	@Lazy
	@Autowired
	private StageManager stageManager;

	private final ObservableList<Estudiante> lista = FXCollections.observableArrayList();

	@Override
	public void initialize(URL location, ResourceBundle resources) {
		colId.setCellValueFactory(new PropertyValueFactory<>("id"));
		colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
		colApellidos.setCellValueFactory(new PropertyValueFactory<>("apellidos"));
		colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
		colDni.setCellValueFactory(new PropertyValueFactory<>("dni"));
		tablaEstudiantes.setItems(lista);
		tablaEstudiantes.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
			if (sel != null)
				cargarEnFormulario(sel);
		});
		cargarTabla();
		Platform.runLater(() -> HelpManager.registrar(tablaEstudiantes.getScene(), "gestion_estudiantes"));
	}

	private void cargarTabla() {
		try {
			lista.setAll(estudianteService.listarTodos());
		} catch (Exception e) {
			AlertaUtil.error("Error", "No se pudieron cargar los estudiantes: " + e.getMessage());
		}
	}

	private void cargarEnFormulario(Estudiante e) {
		lblId.setText(String.valueOf(e.getId()));
		txtNombre.setText(e.getNombre());
		txtApellidos.setText(e.getApellidos());
		txtEmail.setText(e.getEmail());
		txtUsuario.setText(e.getNombreUsuario());
		txtPassword.clear();
		txtDni.setText(e.getDni() != null ? e.getDni() : "");
		dpFechaNac.setValue(e.getFechaNacimiento());
	}

	@FXML
	private void guardar(ActionEvent event) {
		try {
			boolean nuevo = lblId.getText().isBlank();
			Estudiante est = nuevo ? new Estudiante() : estudianteService.buscarPorId(Long.parseLong(lblId.getText()));
			if (nuevo) {
				est.setRol(Usuario.Rol.ESTUDIANTE);
				if (txtPassword.getText().isBlank())
					throw new ValidacionException("La contraseña es obligatoria al dar de alta un estudiante.");
			}
			est.setNombre(txtNombre.getText().trim());
			est.setApellidos(txtApellidos.getText().trim());
			est.setEmail(txtEmail.getText().trim());
			est.setNombreUsuario(txtUsuario.getText().trim());
			if (!txtPassword.getText().isBlank())
				est.setPassword(txtPassword.getText());
			est.setDni(txtDni.getText().trim().isEmpty() ? null : txtDni.getText().trim());
			est.setFechaNacimiento(dpFechaNac.getValue());
			estudianteService.guardar(est);
			AlertaUtil.info("Guardado", "Estudiante guardado correctamente.");
			limpiar(null);
			cargarTabla();
		} catch (ValidacionException | DuplicadoException ex) {
			AlertaUtil.aviso("Validación", ex.getMessage());
		} catch (Exception ex) {
			AlertaUtil.error("Error", "No se pudo guardar: " + ex.getMessage());
		}
	}

	@FXML
	private void eliminar(ActionEvent event) {
		Estudiante sel = tablaEstudiantes.getSelectionModel().getSelectedItem();
		if (sel == null) {
			AlertaUtil.aviso("Aviso", "Selecciona un estudiante para eliminar.");
			return;
		}
		if (AlertaUtil.confirmar("Confirmar eliminación", "¿Eliminar al estudiante " + sel.getNombreCompleto() + "?")) {
			try {
				estudianteService.eliminar(sel.getId());
				cargarTabla();
				limpiar(null);
			} catch (Exception ex) {
				AlertaUtil.error("Error", "No se pudo eliminar: " + ex.getMessage());
			}
		}
	}

	@FXML
	private void limpiar(ActionEvent event) {
		lblId.setText("");
		txtNombre.clear();
		txtApellidos.clear();
		txtEmail.clear();
		txtUsuario.clear();
		txtPassword.clear();
		txtDni.clear();
		dpFechaNac.setValue(null);
		tablaEstudiantes.getSelectionModel().clearSelection();
	}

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

	@FXML
	private void mostrarAyuda(ActionEvent e) {
		HelpManager.mostrar("gestion_estudiantes");
	}
}
