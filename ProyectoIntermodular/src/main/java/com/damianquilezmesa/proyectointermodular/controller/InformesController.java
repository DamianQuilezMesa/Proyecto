package com.damianquilezmesa.proyectointermodular.controller;

import com.damianquilezmesa.proyectointermodular.config.StageManager;
import com.damianquilezmesa.proyectointermodular.modelo.FormacionEmpresa;
import com.damianquilezmesa.proyectointermodular.modelo.Usuario;
import com.damianquilezmesa.proyectointermodular.services.FormacionEmpresaService;
import com.damianquilezmesa.proyectointermodular.services.PdfService;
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

import java.awt.Desktop;
import java.io.File;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controlador de la pantalla de Informes y exportación PDF.
 *
 * <p>
 * Centraliza las dos modalidades de exportación a PDF del sistema:
 *
 * <ul>
 * <li><b>Informe individual de seguimiento:</b> genera un PDF completo con
 * todos los datos de la formación seleccionada (estudiante, empresa, tutores,
 * faltas y calificación). Accesible para todos los perfiles con permisos sobre
 * al menos una formación.</li>
 * <li><b>Resumen de grupo:</b> genera un PDF con la tabla consolidada de todos
 * los alumnos del tutor docente activo. Solo disponible para el perfil TUTOR (y
 * ADMIN). Se genera con las formaciones visibles en la tabla.</li>
 * </ul>
 *
 * <p>
 * El PDF generado se abre automáticamente con el visor predeterminado del
 * sistema operativo mediante {@link Desktop#open(File)}.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 * @see PdfService
 */
@Controller
public class InformesController implements Initializable {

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
	private TableColumn<FormacionEmpresa, String> colCalif;

	/**
	 * Botón de resumen de grupo; se oculta para los perfiles que no sean
	 * TUTOR/ADMIN.
	 */
	@FXML
	private Button btnResumenGrupo;

	// Servicios
	@Autowired
	private PdfService pdfService;
	@Autowired
	private FormacionEmpresaService formacionService;
	@Lazy
	@Autowired
	private StageManager stageManager;

	private final ObservableList<FormacionEmpresa> lista = FXCollections.observableArrayList();

	/**
	 * Inicializa la tabla de formaciones filtradas por rol y configura la
	 * visibilidad del botón de resumen de grupo.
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
		colCalif.setCellValueFactory(cd -> new SimpleStringProperty(
				cd.getValue().getCalificacion() != null ? cd.getValue().getCalificacion().toPlainString()
						: "Pendiente"));

		tablaFormaciones.setItems(lista);
		cargarFormaciones();

		// El resumen de grupo solo es útil para Tutor y Admin
		Usuario.Rol rol = SesionActual.activa() ? SesionActual.getUsuario().getRol() : null;
		btnResumenGrupo.setVisible(rol == Usuario.Rol.TUTOR || rol == Usuario.Rol.ADMIN);
		btnResumenGrupo.setManaged(btnResumenGrupo.isVisible());

		Platform.runLater(() -> HelpManager.registrar(tablaFormaciones.getScene(), "informes"));
	}

	/**
	 * Carga en la tabla las formaciones visibles según el rol del usuario activo.
	 * El TUTOR_EMPRESA solo ve las suyas; el resto ve todas.
	 */
	private void cargarFormaciones() {
		try {
			List<FormacionEmpresa> formaciones;
			if (!SesionActual.activa()) {
				formaciones = formacionService.listarTodas();
			} else {
				formaciones = switch (SesionActual.getUsuario().getRol()) {
				case TUTOR_EMPRESA -> formacionService.listarPorTutorEmpresa(SesionActual.getUsuario().getId());
				default -> formacionService.listarTodas();
				};
			}
			lista.setAll(formaciones);
		} catch (Exception e) {
			AlertaUtil.error("Error", "No se pudieron cargar las formaciones: " + e.getMessage());
		}
	}

	/**
	 * Genera y abre el informe PDF individual de la formación seleccionada. Muestra
	 * un aviso si no hay ninguna fila seleccionada en la tabla.
	 *
	 * @param event evento de acción del botón Informe individual
	 */
	@FXML
	private void exportarIndividual(ActionEvent event) {
		FormacionEmpresa sel = tablaFormaciones.getSelectionModel().getSelectedItem();
		if (sel == null) {
			AlertaUtil.aviso("Aviso", "Selecciona una formación de la tabla para generar el informe.");
			return;
		}
		generarYAbrirPdf(() -> pdfService.generarInformeIndividual(sel), "informe_seguimiento");
	}

	/**
	 * Genera y abre el PDF de resumen del grupo del tutor docente activo. Usa todas
	 * las formaciones cargadas en la tabla.
	 *
	 * @param event evento de acción del botón Resumen de grupo
	 */
	@FXML
	private void exportarResumenGrupo(ActionEvent event) {
		if (lista.isEmpty()) {
			AlertaUtil.aviso("Aviso", "No hay formaciones cargadas para generar el resumen.");
			return;
		}
		String tutor = SesionActual.activa() ? SesionActual.getUsuario().getNombreCompleto() : "Desconocido";
		generarYAbrirPdf(() -> pdfService.generarResumenGrupo(lista, tutor), "resumen_grupo");
	}

	/**
	 * Ejecuta la generación del PDF en el hilo de la UI y lo abre con el visor
	 * predeterminado del sistema operativo.
	 *
	 * @param generador  lambda que genera el {@code File} PDF
	 * @param nombreTipo nombre descriptivo del informe (para el mensaje de error)
	 */
	private void generarYAbrirPdf(PdfGenerador generador, String nombreTipo) {
		try {
			File pdf = generador.generar();
			if (Desktop.isDesktopSupported()) {
				Desktop.getDesktop().open(pdf);
				AlertaUtil.info("PDF generado",
						"El informe se ha generado correctamente y se ha abierto con el visor del sistema.\n\nGuardado en:\n"
								+ pdf.getAbsolutePath());
			} else {
				AlertaUtil.info("PDF generado",
						"El informe se ha generado en la carpeta \"informes\" del proyecto.\n\nRuta completa:\n"
								+ pdf.getAbsolutePath());
			}
		} catch (Exception ex) {
			AlertaUtil.error("Error al generar PDF", "No se pudo generar el " + nombreTipo + ": " + ex.getMessage());
		}
	}

	/** Interfaz funcional para aislar la generación del PDF. */
	@FunctionalInterface
	private interface PdfGenerador {
		/**
		 * Genera el PDF y devuelve el fichero resultante.
		 *
		 * @return fichero PDF generado
		 * @throws Exception si ocurre un error durante la generación
		 */
		File generar() throws Exception;
	}

	/**
	 * Navega al panel correspondiente al rol del usuario activo.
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
		case ESTUDIANTE -> stageManager.switchScene(FxmlView.PANEL_ESTUDIANTE);
		default -> stageManager.switchScene(FxmlView.PANEL_ADMIN);
		}
	}

	/**
	 * Abre la ventana de ayuda contextual de esta pantalla.
	 *
	 * @param e evento de acción del botón de ayuda
	 */
	@FXML
	private void mostrarAyuda(ActionEvent e) {
		HelpManager.mostrar("informes");
	}
}
