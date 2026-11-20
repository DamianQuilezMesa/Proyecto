package com.damianquilezmesa.proyectointermodular.controller;

import com.damianquilezmesa.proyectointermodular.config.StageManager;
import com.damianquilezmesa.proyectointermodular.exception.DuplicadoException;
import com.damianquilezmesa.proyectointermodular.exception.ValidacionException;
import com.damianquilezmesa.proyectointermodular.modelo.FormacionEmpresa;
import com.damianquilezmesa.proyectointermodular.modelo.ValoracionEmpresa;
import com.damianquilezmesa.proyectointermodular.services.FormacionEmpresaService;
import com.damianquilezmesa.proyectointermodular.services.ValoracionEmpresaService;
import com.damianquilezmesa.proyectointermodular.util.AlertaUtil;
import com.damianquilezmesa.proyectointermodular.util.HelpManager;
import com.damianquilezmesa.proyectointermodular.util.SesionActual;
import com.damianquilezmesa.proyectointermodular.view.FxmlView;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Controller;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controlador de la pantalla de valoración de la empresa por parte del
 * estudiante.
 *
 * <p>
 * Solo es accesible para el perfil <b>ESTUDIANTE</b>. Permite al alumno enviar
 * una única valoración anónima sobre la empresa donde ha realizado la
 * formación, puntuando cuatro dimensiones del 1 al 5 y añadiendo un comentario
 * libre.
 *
 * <p>
 * Si ya existe una valoración para la formación activa, el formulario se carga
 * en modo consulta y muestra los datos previamente enviados con un mensaje
 * informativo.
 *
 * <p>
 * La valoración queda registrada en la base de datos y puede ser consultada por
 * el Administrador y el Tutor Docente a través del informe PDF individual.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 * @see ValoracionEmpresaService
 * @see ValoracionEmpresa
 */
@Controller
public class ValoracionController implements Initializable {

	// Formulario
	/** Nombre de la empresa que se está valorando (solo lectura). */
	@FXML
	private Label lblEmpresa;

	/** Selector de puntuación de organización y ambiente (1–5). */
	@FXML
	private ComboBox<Integer> cbOrganizacion;

	/** Selector de puntuación de aprendizaje obtenido (1–5). */
	@FXML
	private ComboBox<Integer> cbAprendizaje;

	/** Selector de puntuación del trato recibido (1–5). */
	@FXML
	private ComboBox<Integer> cbTrato;

	/** Selector de puntuación de satisfacción general (1–5). */
	@FXML
	private ComboBox<Integer> cbSatisfaccion;

	/** Campo de texto libre para el comentario del estudiante. */
	@FXML
	private TextArea txtComentario;

	/** Mensaje de estado que informa si ya existe una valoración enviada. */
	@FXML
	private Label lblEstado;

	/** Botón de envío; se deshabilita si ya existe una valoración. */
	@FXML
	private Button btnEnviar;

	// Servicios
	@Autowired
	private ValoracionEmpresaService valoracionService;
	@Autowired
	private FormacionEmpresaService formacionService;
	@Lazy
	@Autowired
	private StageManager stageManager;

	/** Formación activa del estudiante logueado. */
	private FormacionEmpresa formacionActiva;

	/**
	 * Inicializa el formulario cargando la formación activa del estudiante. Si ya
	 * existe una valoración, muestra los datos en modo consulta.
	 */
	@Override
	public void initialize(URL location, ResourceBundle resources) {
		cbOrganizacion.setItems(FXCollections.observableArrayList(1, 2, 3, 4, 5));
		cbAprendizaje.setItems(FXCollections.observableArrayList(1, 2, 3, 4, 5));
		cbTrato.setItems(FXCollections.observableArrayList(1, 2, 3, 4, 5));
		cbSatisfaccion.setItems(FXCollections.observableArrayList(1, 2, 3, 4, 5));

		if (!SesionActual.activa()) {
			lblEstado.setText("Sin sesión activa.");
			return;
		}

		try {
			Optional<FormacionEmpresa> opt = formacionService
					.buscarActivaPorEstudiante(SesionActual.getUsuario().getId());

			if (opt.isEmpty()) {
				lblEmpresa.setText("Sin formación activa");
				lblEstado.setText("No tienes ninguna formación activa asignada.");
				btnEnviar.setDisable(true);
				return;
			}

			formacionActiva = opt.get();
			lblEmpresa.setText(formacionActiva.getEmpresa().getNombre());

			// Comprobar si ya existe una valoración
			Optional<ValoracionEmpresa> valOpt = valoracionService.buscarPorFormacion(formacionActiva.getId());

			if (valOpt.isPresent()) {
				cargarValoracion(valOpt.get());
				lblEstado.setText("✓ Ya enviaste tu valoración. Se muestra solo para consulta.");
				btnEnviar.setDisable(true);
			} else {
				lblEstado.setText("Aún no has enviado tu valoración. Todos los campos son obligatorios.");
				btnEnviar.setDisable(false);
			}
		} catch (Exception ex) {
			AlertaUtil.error("Error", "No se pudo cargar la información: " + ex.getMessage());
		}

		Platform.runLater(() -> HelpManager.registrar(lblEmpresa.getScene(), "valoracion"));
	}

	/**
	 * Carga los datos de una valoración existente en los campos del formulario para
	 * su visualización en modo solo lectura.
	 *
	 * @param v valoración ya enviada
	 */
	private void cargarValoracion(ValoracionEmpresa v) {
		cbOrganizacion.setValue(v.getNotaOrganizacion());
		cbAprendizaje.setValue(v.getNotaAprendizaje());
		cbTrato.setValue(v.getNotaTrato());
		cbSatisfaccion.setValue(v.getNotaSatisfaccion());
		txtComentario.setText(v.getComentario() != null ? v.getComentario() : "");
		cbOrganizacion.setDisable(true);
		cbAprendizaje.setDisable(true);
		cbTrato.setDisable(true);
		cbSatisfaccion.setDisable(true);
		txtComentario.setEditable(false);
	}

	/**
	 * Valida y envía la valoración. Crea un objeto {@link ValoracionEmpresa} con
	 * los datos del formulario y lo persiste mediante el servicio.
	 *
	 * @param event evento de acción del botón Enviar valoración
	 */
	@FXML
	private void enviar(ActionEvent event) {
		if (formacionActiva == null)
			return;
		try {
			if (cbOrganizacion.getValue() == null || cbAprendizaje.getValue() == null || cbTrato.getValue() == null
					|| cbSatisfaccion.getValue() == null)
				throw new ValidacionException("Debes puntuar todos los criterios antes de enviar.");

			ValoracionEmpresa v = new ValoracionEmpresa();
			v.setFormacion(formacionActiva);
			v.setNotaOrganizacion(cbOrganizacion.getValue());
			v.setNotaAprendizaje(cbAprendizaje.getValue());
			v.setNotaTrato(cbTrato.getValue());
			v.setNotaSatisfaccion(cbSatisfaccion.getValue());
			v.setComentario(txtComentario.getText().trim().isEmpty() ? null : txtComentario.getText().trim());

			valoracionService.guardar(v);
			AlertaUtil.info("Valoración enviada", "Tu valoración ha sido registrada. Media: " + v.getMediaTotal()
					+ " / 5.0\n" + "Gracias por tu opinión.");
			cargarValoracion(v);
			lblEstado.setText("✓ Valoración enviada correctamente.");
			btnEnviar.setDisable(true);

		} catch (ValidacionException | DuplicadoException ex) {
			AlertaUtil.aviso("Aviso", ex.getMessage());
		} catch (Exception ex) {
			AlertaUtil.error("Error", "No se pudo guardar: " + ex.getMessage());
		}
	}

	/**
	 * Navega de vuelta al panel del estudiante.
	 *
	 * @param e evento de acción del botón Volver
	 */
	@FXML
	private void volver(ActionEvent e) {
		stageManager.switchScene(FxmlView.PANEL_ESTUDIANTE);
	}

	/**
	 * Abre la ventana de ayuda contextual de esta pantalla.
	 *
	 * @param e evento de acción del botón de ayuda
	 */
	@FXML
	private void mostrarAyuda(ActionEvent e) {
		HelpManager.mostrar("valoracion");
	}
}
