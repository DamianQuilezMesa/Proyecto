package com.damianquilezmesa.proyectointermodular.controller;

import com.damianqm.tarea3adt.componentes.CampoPassword;
import com.damianquilezmesa.proyectointermodular.config.StageManager;
import com.damianquilezmesa.proyectointermodular.exception.ValidacionException;
import com.damianquilezmesa.proyectointermodular.modelo.Usuario;
import com.damianquilezmesa.proyectointermodular.repositorios.UsuarioRepository;
import com.damianquilezmesa.proyectointermodular.util.AlertaUtil;
import com.damianquilezmesa.proyectointermodular.util.HelpManager;
import com.damianquilezmesa.proyectointermodular.util.SesionActual;
import com.damianquilezmesa.proyectointermodular.view.FxmlView;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Controller;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controlador de la pantalla "Mi Perfil".
 *
 * <p>
 * Permite a cualquier usuario autenticado consultar y modificar sus propios
 * datos: nombre, apellidos, teléfono y contraseña. El nombre de usuario, email
 * y rol son de solo lectura para evitar inconsistencias en el sistema.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Controller
public class MiPerfilController implements Initializable {

	@FXML
	private Label lblUsuario;
	@FXML
	private Label lblRol;
	@FXML
	private Label lblEmail;
	@FXML
	private TextField txtNombre;
	@FXML
	private TextField txtApellidos;
	@FXML
	private TextField txtTelefono;
	@FXML
	private CampoPassword cpPassword;

	@Autowired
	private UsuarioRepository usuarioRepository;
	@Lazy
	@Autowired
	private StageManager stageManager;

	/**
	 * Carga los datos del usuario activo en el formulario al inicializar la vista.
	 */
	@Override
	public void initialize(URL location, ResourceBundle resources) {
		if (!SesionActual.activa())
			return;
		Usuario u = SesionActual.getUsuario();
		lblUsuario.setText(u.getNombreUsuario());
		lblRol.setText(u.getRol().name());
		lblEmail.setText(u.getEmail());
		txtNombre.setText(u.getNombre());
		txtApellidos.setText(u.getApellidos());
		txtTelefono.setText(u.getTelefono() != null ? u.getTelefono() : "");
		Platform.runLater(() -> HelpManager.registrar(txtNombre.getScene(), "mi_perfil"));
	}

	/**
	 * Guarda los cambios realizados en los datos del usuario activo. La contraseña
	 * solo se actualiza si el campo no está vacío.
	 *
	 * @param event evento de acción del botón Guardar
	 */
	@FXML
	private void guardar(ActionEvent event) {
		try {
			if (txtNombre.getText().isBlank())
				throw new ValidacionException("El nombre no puede estar vacío.");
			if (txtApellidos.getText().isBlank())
				throw new ValidacionException("Los apellidos no pueden estar vacíos.");

			Usuario u = usuarioRepository.findById(SesionActual.getUsuario().getId())
					.orElseThrow(() -> new ValidacionException("Usuario no encontrado."));
			u.setNombre(txtNombre.getText().trim());
			u.setApellidos(txtApellidos.getText().trim());
			u.setTelefono(txtTelefono.getText().trim());
			if (!cpPassword.getText().isBlank())
				u.setPassword(cpPassword.getText());
			usuarioRepository.save(u);
			// Actualizar también la sesión en memoria
			SesionActual.iniciar(u);
			AlertaUtil.info("Guardado", "Tus datos han sido actualizados correctamente.");
			cpPassword.clear();
		} catch (ValidacionException ex) {
			AlertaUtil.aviso("Validación", ex.getMessage());
		} catch (Exception ex) {
			AlertaUtil.error("Error", "No se pudo guardar: " + ex.getMessage());
		}
	}

	/**
	 * Navega al panel del usuario activo según su rol.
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
		case ESTUDIANTE -> stageManager.switchScene(FxmlView.PANEL_ESTUDIANTE);
		case TUTOR_EMPRESA -> stageManager.switchScene(FxmlView.PANEL_TUTOREMPRESA);
		case TUTOR -> stageManager.switchScene(FxmlView.PANEL_TUTOR);
		default -> stageManager.switchScene(FxmlView.PANEL_ADMIN);
		}
	}

	/** Abre la ventana de ayuda contextual. */
	@FXML
	private void mostrarAyuda(ActionEvent e) {
		HelpManager.mostrar("mi_perfil");
	}
}
