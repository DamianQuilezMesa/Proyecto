package com.damianquilezmesa.proyectointermodular.controller;

import com.damianquilezmesa.proyectointermodular.config.StageManager;
import com.damianquilezmesa.proyectointermodular.exception.DuplicadoException;
import com.damianquilezmesa.proyectointermodular.exception.ValidacionException;
import com.damianquilezmesa.proyectointermodular.modelo.FaltaAsistencia;
import com.damianquilezmesa.proyectointermodular.modelo.FormacionEmpresa;
import com.damianquilezmesa.proyectointermodular.modelo.Usuario;
import com.damianquilezmesa.proyectointermodular.services.FaltaAsistenciaService;
import com.damianquilezmesa.proyectointermodular.services.FormacionEmpresaService;
import com.damianquilezmesa.proyectointermodular.util.AlertaUtil;
import com.damianquilezmesa.proyectointermodular.util.HelpManager;
import com.damianquilezmesa.proyectointermodular.util.SesionActual;
import com.damianquilezmesa.proyectointermodular.view.FxmlView;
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
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controlador de la pantalla de Registro de Faltas de Asistencia.
 *
 * <p>
 * Filtra las formaciones visibles según el rol del usuario activo:
 * <ul>
 * <li>TUTOR_EMPRESA: solo ve las formaciones que él tutoriza.</li>
 * <li>ESTUDIANTE: solo ve su formación activa.</li>
 * <li>ADMIN / TUTOR: ven todas las formaciones.</li>
 * </ul>
 *
 * @author Damián Quílez Mesa
 * @version 1.1
 * @since 2026
 */
@Controller
public class RegistroFaltasController implements Initializable {

	@FXML
	private ComboBox<FormacionEmpresa> cbFormacion;
	@FXML
	private DatePicker dpFecha;
	@FXML
	private ComboBox<FaltaAsistencia.TipoFalta> cbTipo;
	@FXML
	private CheckBox chkJustificada;
	@FXML
	private TextField txtObservaciones;

	@FXML
	private TableView<FaltaAsistencia> tablaFaltas;
	@FXML
	private TableColumn<FaltaAsistencia, String> colFecha;
	@FXML
	private TableColumn<FaltaAsistencia, String> colTipo;
	@FXML
	private TableColumn<FaltaAsistencia, Boolean> colJustificada;

	@Autowired
	private FaltaAsistenciaService faltaService;
	@Autowired
	private FormacionEmpresaService formacionService;
	@Lazy
	@Autowired
	private StageManager stageManager;

	private final ObservableList<FaltaAsistencia> lista = FXCollections.observableArrayList();

	@Override
	public void initialize(URL location, ResourceBundle resources) {
		colFecha.setCellValueFactory(cd -> new SimpleStringProperty(
				cd.getValue().getFecha() != null ? cd.getValue().getFecha().toString() : ""));
		colTipo.setCellValueFactory(cd -> new SimpleStringProperty(
				cd.getValue().getTipoFalta() != null ? cd.getValue().getTipoFalta().name() : ""));
		colJustificada.setCellValueFactory(new PropertyValueFactory<>("justificada"));
		tablaFaltas.setItems(lista);

		cbTipo.setItems(FXCollections.observableArrayList(FaltaAsistencia.TipoFalta.values()));

		// Cargar formaciones según rol
		List<FormacionEmpresa> formaciones = cargarFormacionesPorRol();
		cbFormacion.setItems(FXCollections.observableArrayList(formaciones));

		// Si solo hay una formación, preseleccionarla
		if (formaciones.size() == 1) {
			cbFormacion.setValue(formaciones.get(0));
			cargarFaltas(formaciones.get(0).getId());
		}

		cbFormacion.valueProperty().addListener((obs, old, sel) -> {
			if (sel != null)
				cargarFaltas(sel.getId());
			else
				lista.clear();
		});
	}

	private List<FormacionEmpresa> cargarFormacionesPorRol() {
		if (!SesionActual.activa())
			return formacionService.listarActivas();
		Usuario u = SesionActual.getUsuario();
		return switch (u.getRol()) {
		case TUTOR_EMPRESA -> formacionService.listarPorTutorEmpresa(u.getId());
		case ESTUDIANTE -> {
			Optional<FormacionEmpresa> fe = formacionService.buscarActivaPorEstudiante(u.getId());
			yield fe.map(List::of).orElse(List.of());
		}
		default -> formacionService.listarTodas();
		};
	}

	private void cargarFaltas(Long formacionId) {
		try {
			lista.setAll(faltaService.listarPorFormacion(formacionId));
		} catch (Exception e) {
			AlertaUtil.error("Error", "No se pudieron cargar las faltas: " + e.getMessage());
		}
	}

	@FXML
	private void registrar(ActionEvent event) {
		try {
			if (cbFormacion.getValue() == null) {
				AlertaUtil.aviso("Aviso", "Selecciona una formación.");
				return;
			}
			FaltaAsistencia fa = new FaltaAsistencia();
			fa.setFormacion(cbFormacion.getValue());
			fa.setFecha(dpFecha.getValue());
			fa.setTipoFalta(cbTipo.getValue());
			fa.setJustificada(chkJustificada.isSelected());
			fa.setObservaciones(txtObservaciones.getText().trim());
			faltaService.guardar(fa);
			AlertaUtil.info("Registrado", "Falta registrada correctamente.");
			limpiar(null);
			cargarFaltas(cbFormacion.getValue().getId());
		} catch (ValidacionException | DuplicadoException ex) {
			AlertaUtil.aviso("Validación", ex.getMessage());
		} catch (Exception ex) {
			AlertaUtil.error("Error", "No se pudo registrar: " + ex.getMessage());
		}
	}

	@FXML
	private void eliminar(ActionEvent event) {
		FaltaAsistencia sel = tablaFaltas.getSelectionModel().getSelectedItem();
		if (sel == null) {
			AlertaUtil.aviso("Aviso", "Selecciona una falta.");
			return;
		}
		if (AlertaUtil.confirmar("Confirmar", "¿Eliminar la falta del " + sel.getFecha() + "?")) {
			try {
				faltaService.eliminar(sel.getId());
				cargarFaltas(cbFormacion.getValue().getId());
			} catch (Exception ex) {
				AlertaUtil.error("Error", ex.getMessage());
			}
		}
	}

	@FXML
	private void limpiar(ActionEvent e) {
		dpFecha.setValue(null);
		cbTipo.setValue(null);
		chkJustificada.setSelected(false);
		txtObservaciones.clear();
		tablaFaltas.getSelectionModel().clearSelection();
	}

	@FXML
	private void volver(ActionEvent e) {
		if (!SesionActual.activa()) {
			stageManager.switchScene(FxmlView.LOGIN);
			return;
		}
		switch (SesionActual.getUsuario().getRol()) {
		case TUTOR_EMPRESA -> stageManager.switchScene(FxmlView.PANEL_TUTOREMPRESA);
		case ESTUDIANTE -> stageManager.switchScene(FxmlView.PANEL_ESTUDIANTE);
		default -> stageManager.switchScene(FxmlView.PANEL_ADMIN);
		}
	}

	@FXML
	private void mostrarAyuda(ActionEvent e) {
		HelpManager.mostrar("registro_faltas");
	}
}
