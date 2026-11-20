package com.damianquilezmesa.proyectointermodular.controller;

import com.damianqm.tarea3adt.componentes.CampoPassword;
import com.damianquilezmesa.proyectointermodular.config.StageManager;
import com.damianquilezmesa.proyectointermodular.exception.AutenticacionException;
import com.damianquilezmesa.proyectointermodular.exception.ValidacionException;
import com.damianquilezmesa.proyectointermodular.modelo.Usuario;
import com.damianquilezmesa.proyectointermodular.services.UsuarioService;
import com.damianquilezmesa.proyectointermodular.util.AlertaUtil;
import com.damianquilezmesa.proyectointermodular.util.HelpManager;
import com.damianquilezmesa.proyectointermodular.util.SesionActual;
import com.damianquilezmesa.proyectointermodular.view.FxmlView;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Controller;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controlador de la pantalla de inicio de sesión.
 *
 * <p>Delega la autenticación en {@link UsuarioService} y, según el rol
 * del usuario autenticado, redirige al panel correspondiente.
 *
 * @author Damián Quílez Mesa
 * @version 1.1
 * @since 2026
 */
@Controller
public class LoginController implements Initializable {

    @FXML private TextField     username;
    @FXML private CampoPassword password;
    @FXML private Label         lblLogin;
    @FXML private Button        btnLogin;

    @Autowired private UsuarioService usuarioService;
    @Lazy @Autowired private StageManager stageManager;

    @FXML
    private void login(ActionEvent event) {
        lblLogin.setText("");
        try {
            Usuario u = usuarioService.autenticar(username.getText(), password.getText());
            SesionActual.iniciar(u);
            redirigirPorRol(u.getRol());
        } catch (ValidacionException e) {
            lblLogin.setText(e.getMessage());
        } catch (AutenticacionException e) {
            lblLogin.setText("Credenciales incorrectas.");
            AlertaUtil.aviso("Acceso denegado", e.getMessage());
        } catch (Exception e) {
            AlertaUtil.error("Error inesperado", "No se pudo completar el inicio de sesión: " + e.getMessage());
        }
    }

    private void redirigirPorRol(Usuario.Rol rol) {
        switch (rol) {
            case ADMIN        -> stageManager.switchScene(FxmlView.PANEL_ADMIN);
            case TUTOR        -> stageManager.switchScene(FxmlView.PANEL_TUTOR);
            case TUTOR_EMPRESA -> stageManager.switchScene(FxmlView.PANEL_TUTOREMPRESA);
            case ESTUDIANTE   -> stageManager.switchScene(FxmlView.PANEL_ESTUDIANTE);
            default           -> stageManager.switchScene(FxmlView.PANEL_ADMIN);
        }
    }

    @FXML
    private void mostrarAyuda(ActionEvent e) {
        HelpManager.mostrar("login");
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        lblLogin.setText("");
        Platform.runLater(() -> HelpManager.registrar(username.getScene(), "login"));
    }
}
