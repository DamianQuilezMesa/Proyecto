package com.damianquilezmesa.proyectointermodular.controller;

import com.damianquilezmesa.proyectointermodular.config.StageManager;
import com.damianquilezmesa.proyectointermodular.exception.ValidacionException;
import com.damianquilezmesa.proyectointermodular.modelo.Empresa;
import com.damianquilezmesa.proyectointermodular.modelo.TutorEmpresa;
import com.damianquilezmesa.proyectointermodular.modelo.Usuario;
import com.damianquilezmesa.proyectointermodular.services.EmpresaService;
import com.damianquilezmesa.proyectointermodular.services.TutorEmpresaService;
import com.damianquilezmesa.proyectointermodular.util.AlertaUtil;
import com.damianquilezmesa.proyectointermodular.util.HelpManager;
import com.damianquilezmesa.proyectointermodular.util.SesionActual;
import com.damianquilezmesa.proyectointermodular.view.FxmlView;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.application.Platform;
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
 * Controlador de la pantalla de Gestión de Tutores de Empresa.
 *
 * <p>
 * Permite crear, modificar y eliminar tutores de empresa vinculándolos a su
 * empresa correspondiente.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Controller
public class GestionTutoresEmpresaController implements Initializable {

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
	private TextField txtCargo;
	@FXML
	private ComboBox<Empresa> cbEmpresa;

	@FXML
	private TableView<TutorEmpresa> tablaTutores;
	@FXML
	private TableColumn<TutorEmpresa, Long> colId;
	@FXML
	private TableColumn<TutorEmpresa, String> colNombre;
	@FXML
	private TableColumn<TutorEmpresa, String> colApellidos;
	@FXML
	private TableColumn<TutorEmpresa, String> colCargo;
	@FXML
	private TableColumn<TutorEmpresa, String> colEmpresa;

	@Autowired
	private TutorEmpresaService tutorService;
	@Autowired
	private EmpresaService empresaService;
	@Lazy
	@Autowired
	private StageManager stageManager;

	private final ObservableList<TutorEmpresa> lista = FXCollections.observableArrayList();

	@Override
	public void initialize(URL location, ResourceBundle resources) {
		colId.setCellValueFactory(new PropertyValueFactory<>("id"));
		colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
		colApellidos.setCellValueFactory(new PropertyValueFactory<>("apellidos"));
		colCargo.setCellValueFactory(new PropertyValueFactory<>("cargo"));
		// empresa via toString
		colEmpresa.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(
				cd.getValue().getEmpresa() != null ? cd.getValue().getEmpresa().getNombre() : ""));
		tablaTutores.setItems(lista);
		tablaTutores.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
			if (sel != null)
				cargarEnFormulario(sel);
		});
		cbEmpresa.setItems(FXCollections.observableArrayList(empresaService.listarTodas()));
		cargarTabla();
		Platform.runLater(() -> HelpManager.registrar(tablaTutores.getScene(), "gestion_tutores_empresa"));
	}

	private void cargarTabla() {
		try {
			lista.setAll(tutorService.listarTodos());
		} catch (Exception e) {
			AlertaUtil.error("Error", "No se pudieron cargar los tutores: " + e.getMessage());
		}
	}

	private void cargarEnFormulario(TutorEmpresa t) {
		lblId.setText(String.valueOf(t.getId()));
		txtNombre.setText(t.getNombre());
		txtApellidos.setText(t.getApellidos());
		txtEmail.setText(t.getEmail());
		txtUsuario.setText(t.getNombreUsuario());
		txtPassword.clear();
		txtCargo.setText(t.getCargo() != null ? t.getCargo() : "");
		cbEmpresa.setValue(t.getEmpresa());
	}

	@FXML
	private void guardar(ActionEvent event) {
		try {
			TutorEmpresa te = lblId.getText().isBlank() ? new TutorEmpresa()
					: tutorService.buscarPorId(Long.parseLong(lblId.getText()));
			te.setNombre(txtNombre.getText().trim());
			te.setApellidos(txtApellidos.getText().trim());
			te.setEmail(txtEmail.getText().trim());
			te.setNombreUsuario(txtUsuario.getText().trim());
			if (!txtPassword.getText().isBlank())
				te.setPassword(txtPassword.getText());
			te.setCargo(txtCargo.getText().trim());
			te.setEmpresa(cbEmpresa.getValue());
			te.setRol(Usuario.Rol.TUTOR_EMPRESA);
			tutorService.guardar(te);
			AlertaUtil.info("Guardado", "Tutor de empresa guardado correctamente.");
			limpiar(null);
			cargarTabla();
			Platform.runLater(() -> HelpManager.registrar(tablaTutores.getScene(), "gestion_tutores_empresa"));
		} catch (ValidacionException ex) {
			AlertaUtil.aviso("Validación", ex.getMessage());
		} catch (Exception ex) {
			AlertaUtil.error("Error", "No se pudo guardar: " + ex.getMessage());
		}
	}

	@FXML
	private void eliminar(ActionEvent event) {
		TutorEmpresa sel = tablaTutores.getSelectionModel().getSelectedItem();
		if (sel == null) {
			AlertaUtil.aviso("Aviso", "Selecciona un tutor.");
			return;
		}
		if (AlertaUtil.confirmar("Confirmar", "¿Eliminar al tutor " + sel.getNombreCompleto() + "?")) {
			try {
				tutorService.eliminar(sel.getId());
				cargarTabla();
				limpiar(null);
			} catch (Exception ex) {
				AlertaUtil.error("Error", "No se pudo eliminar: " + ex.getMessage());
			}
		}
	}

	@FXML
	private void limpiar(ActionEvent e) {
		lblId.setText("");
		txtNombre.clear();
		txtApellidos.clear();
		txtEmail.clear();
		txtUsuario.clear();
		txtPassword.clear();
		txtCargo.clear();
		cbEmpresa.setValue(null);
		tablaTutores.getSelectionModel().clearSelection();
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
		HelpManager.mostrar("gestion_tutores_empresa");
	}
}
