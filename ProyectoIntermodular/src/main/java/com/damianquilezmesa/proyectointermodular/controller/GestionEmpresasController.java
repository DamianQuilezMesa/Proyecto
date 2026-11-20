package com.damianquilezmesa.proyectointermodular.controller;

import com.damianquilezmesa.proyectointermodular.config.StageManager;
import com.damianquilezmesa.proyectointermodular.exception.DuplicadoException;
import com.damianquilezmesa.proyectointermodular.exception.ValidacionException;
import com.damianquilezmesa.proyectointermodular.modelo.Empresa;
import com.damianquilezmesa.proyectointermodular.services.EmpresaService;
import com.damianquilezmesa.proyectointermodular.util.AlertaUtil;
import com.damianquilezmesa.proyectointermodular.util.HelpManager;
import com.damianquilezmesa.proyectointermodular.util.SesionActual;
import com.damianquilezmesa.proyectointermodular.modelo.Usuario;
import com.damianquilezmesa.proyectointermodular.view.FxmlView;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.application.Platform;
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
 * Controlador de la pantalla de Gestión de Empresas.
 *
 * <p>
 * Gestiona el alta, modificación y baja de las empresas colaboradoras en el
 * programa de formación en empresa.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Controller
public class GestionEmpresasController implements Initializable {

	@FXML
	private Label lblId;
	@FXML
	private TextField txtNombre;
	@FXML
	private TextField txtCif;
	@FXML
	private TextField txtDireccion;
	@FXML
	private TextField txtTelefono;
	@FXML
	private TextField txtEmail;
	@FXML
	private TextField txtSector;

	@FXML
	private TableView<Empresa> tablaEmpresas;
	@FXML
	private TableColumn<Empresa, Long> colId;
	@FXML
	private TableColumn<Empresa, String> colNombre;
	@FXML
	private TableColumn<Empresa, String> colCif;
	@FXML
	private TableColumn<Empresa, String> colSector;

	@Autowired
	private EmpresaService empresaService;
	@Lazy
	@Autowired
	private StageManager stageManager;

	private final ObservableList<Empresa> lista = FXCollections.observableArrayList();

	@Override
	public void initialize(URL location, ResourceBundle resources) {
		colId.setCellValueFactory(new PropertyValueFactory<>("id"));
		colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
		colCif.setCellValueFactory(new PropertyValueFactory<>("cif"));
		colSector.setCellValueFactory(new PropertyValueFactory<>("sector"));
		tablaEmpresas.setItems(lista);
		tablaEmpresas.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
			if (sel != null)
				cargarEnFormulario(sel);
		});
		cargarTabla();
		Platform.runLater(() -> HelpManager.registrar(tablaEmpresas.getScene(), "gestion_empresas"));
	}

	private void cargarTabla() {
		try {
			lista.setAll(empresaService.listarTodas());
		} catch (Exception e) {
			AlertaUtil.error("Error", "No se pudieron cargar las empresas: " + e.getMessage());
		}
	}

	private void cargarEnFormulario(Empresa emp) {
		lblId.setText(String.valueOf(emp.getId()));
		txtNombre.setText(emp.getNombre());
		txtCif.setText(emp.getCif());
		txtDireccion.setText(emp.getDireccion() != null ? emp.getDireccion() : "");
		txtTelefono.setText(emp.getTelefono() != null ? emp.getTelefono() : "");
		txtEmail.setText(emp.getEmail() != null ? emp.getEmail() : "");
		txtSector.setText(emp.getSector() != null ? emp.getSector() : "");
	}

	@FXML
	private void guardar(ActionEvent event) {
		try {
			Empresa emp = lblId.getText().isBlank() ? new Empresa()
					: empresaService.buscarPorId(Long.parseLong(lblId.getText()));
			emp.setNombre(txtNombre.getText().trim());
			emp.setCif(txtCif.getText().trim());
			emp.setDireccion(txtDireccion.getText().trim());
			emp.setTelefono(txtTelefono.getText().trim());
			emp.setEmail(txtEmail.getText().trim());
			emp.setSector(txtSector.getText().trim());
			empresaService.guardar(emp);
			AlertaUtil.info("Guardado", "Empresa guardada correctamente.");
			limpiar(null);
			cargarTabla();
			Platform.runLater(() -> HelpManager.registrar(tablaEmpresas.getScene(), "gestion_empresas"));
		} catch (ValidacionException | DuplicadoException ex) {
			AlertaUtil.aviso("Validación", ex.getMessage());
		} catch (Exception ex) {
			AlertaUtil.error("Error", "No se pudo guardar: " + ex.getMessage());
		}
	}

	@FXML
	private void eliminar(ActionEvent event) {
		Empresa sel = tablaEmpresas.getSelectionModel().getSelectedItem();
		if (sel == null) {
			AlertaUtil.aviso("Aviso", "Selecciona una empresa.");
			return;
		}
		if (AlertaUtil.confirmar("Confirmar", "¿Eliminar la empresa " + sel.getNombre() + "?")) {
			try {
				empresaService.eliminar(sel.getId());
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
		txtCif.clear();
		txtDireccion.clear();
		txtTelefono.clear();
		txtEmail.clear();
		txtSector.clear();
		tablaEmpresas.getSelectionModel().clearSelection();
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
		HelpManager.mostrar("gestion_empresas");
	}
}
