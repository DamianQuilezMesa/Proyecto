package com.damianquilezmesa.proyectointermodular.controller;

import com.damianquilezmesa.proyectointermodular.config.StageManager;
import com.damianquilezmesa.proyectointermodular.exception.DuplicadoException;
import com.damianquilezmesa.proyectointermodular.exception.ValidacionException;
import com.damianquilezmesa.proyectointermodular.modelo.Usuario;
import com.damianquilezmesa.proyectointermodular.repositorios.UsuarioRepository;
import com.damianquilezmesa.proyectointermodular.util.AlertaUtil;
import com.damianquilezmesa.proyectointermodular.util.HelpManager;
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
 * Controlador de la pantalla de Gestión de Usuarios.
 *
 * <p>
 * Permite al Administrador listar, crear, modificar y eliminar usuarios. La
 * contraseña solo se actualiza si el campo no está vacío al guardar.
 *
 * @author Damián Quílez Mesa
 * @version 1.1
 * @since 2026
 */
@Controller
public class GestionUsuariosController implements Initializable {

	@FXML
	private Label lblId;
	@FXML
	private TextField txtNombreUsuario;
	@FXML
	private TextField txtNombre;
	@FXML
	private TextField txtApellidos;
	@FXML
	private TextField txtEmail;
	@FXML
	private TextField txtTelefono;
	@FXML
	private CampoPassword txtPassword;
	@FXML
	private ComboBox<Usuario.Rol> cbRol;
	@FXML
	private CheckBox chkActivo;

	@FXML
	private TableView<Usuario> tabla;
	@FXML
	private TableColumn<Usuario, Long> colId;
	@FXML
	private TableColumn<Usuario, String> colNombreUsuario;
	@FXML
	private TableColumn<Usuario, String> colNombre;
	@FXML
	private TableColumn<Usuario, String> colEmail;
	@FXML
	private TableColumn<Usuario, Usuario.Rol> colRol;
	@FXML
	private TableColumn<Usuario, Boolean> colActivo;

	@Autowired
	private UsuarioRepository usuarioRepository;
	@Lazy
	@Autowired
	private StageManager stageManager;

	private final ObservableList<Usuario> lista = FXCollections.observableArrayList();

	@Override
	public void initialize(URL location, ResourceBundle resources) {
		colId.setCellValueFactory(new PropertyValueFactory<>("id"));
		colNombreUsuario.setCellValueFactory(new PropertyValueFactory<>("nombreUsuario"));
		colNombre.setCellValueFactory(new PropertyValueFactory<>("nombreCompleto"));
		colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
		colRol.setCellValueFactory(new PropertyValueFactory<>("rol"));
		colActivo.setCellValueFactory(new PropertyValueFactory<>("activo"));
		tabla.setItems(lista);
		tabla.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
			if (sel != null)
				cargarEnFormulario(sel);
		});
		cbRol.setItems(FXCollections.observableArrayList(Usuario.Rol.values()));
		cargarTabla();
		Platform.runLater(() -> HelpManager.registrar(tabla.getScene(), "gestion_usuarios"));
	}

	private void cargarTabla() {
		try {
			lista.setAll(usuarioRepository.findAll());
		} catch (Exception e) {
			AlertaUtil.error("Error", "No se pudieron cargar los usuarios: " + e.getMessage());
		}
	}

	private void cargarEnFormulario(Usuario u) {
		lblId.setText(String.valueOf(u.getId()));
		txtNombreUsuario.setText(u.getNombreUsuario());
		txtNombre.setText(u.getNombre());
		txtApellidos.setText(u.getApellidos());
		txtEmail.setText(u.getEmail());
		txtTelefono.setText(u.getTelefono() != null ? u.getTelefono() : "");
		txtPassword.clear();
		cbRol.setValue(u.getRol());
		chkActivo.setSelected(u.isActivo());
	}

	@FXML
	private void guardar(ActionEvent event) {
		try {
			// Validaciones básicas
			if (txtNombreUsuario.getText().isBlank())
				throw new ValidacionException("El nombre de usuario es obligatorio.");
			if (txtNombre.getText().isBlank())
				throw new ValidacionException("El nombre es obligatorio.");
			if (txtApellidos.getText().isBlank())
				throw new ValidacionException("Los apellidos son obligatorios.");
			if (txtEmail.getText().isBlank())
				throw new ValidacionException("El email es obligatorio.");
			if (cbRol.getValue() == null)
				throw new ValidacionException("Debes seleccionar un rol.");

			boolean nuevo = lblId.getText().isBlank();
			Usuario u = nuevo ? new Usuario()
					: usuarioRepository.findById(Long.parseLong(lblId.getText())).orElseThrow();

			// Contraseña obligatoria en el alta
			if (nuevo && txtPassword.getText().isBlank())
				throw new ValidacionException("La contraseña es obligatoria en el alta.");

			// Comprobación de duplicado de usuario/email en altas
			if (nuevo) {
				if (usuarioRepository.existsByNombreUsuario(txtNombreUsuario.getText().trim()))
					throw new DuplicadoException("Ya existe un usuario con ese nombre de usuario.");
				if (usuarioRepository.existsByEmail(txtEmail.getText().trim()))
					throw new DuplicadoException("Ya existe un usuario con ese email.");
			}

			u.setNombreUsuario(txtNombreUsuario.getText().trim());
			u.setNombre(txtNombre.getText().trim());
			u.setApellidos(txtApellidos.getText().trim());
			u.setEmail(txtEmail.getText().trim());
			u.setTelefono(txtTelefono.getText().trim());
			if (!txtPassword.getText().isBlank())
				u.setPassword(txtPassword.getText());
			u.setRol(cbRol.getValue());
			u.setActivo(chkActivo.isSelected());

			usuarioRepository.save(u);
			AlertaUtil.info("Guardado", "Usuario guardado correctamente.");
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
		Usuario sel = tabla.getSelectionModel().getSelectedItem();
		if (sel == null) {
			AlertaUtil.aviso("Aviso", "Selecciona un usuario.");
			return;
		}
		if (AlertaUtil.confirmar("Confirmar", "¿Eliminar el usuario " + sel.getNombreUsuario() + "?")) {
			try {
				usuarioRepository.deleteById(sel.getId());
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
		txtNombreUsuario.clear();
		txtNombre.clear();
		txtApellidos.clear();
		txtEmail.clear();
		txtTelefono.clear();
		txtPassword.clear();
		cbRol.getSelectionModel().clearSelection();
		chkActivo.setSelected(true);
		tabla.getSelectionModel().clearSelection();
	}

	@FXML
	private void volver(ActionEvent e) {
		stageManager.switchScene(FxmlView.PANEL_ADMIN);
	}

	@FXML
	private void mostrarAyuda(ActionEvent e) {
		HelpManager.mostrar("gestion_usuarios");
	}
}
