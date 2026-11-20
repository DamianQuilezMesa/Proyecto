package com.damianquilezmesa.proyectointermodular.view;

import java.util.ResourceBundle;

/**
 * Enumeración de todas las vistas FXML de la aplicación.
 *
 * <p>
 * Cada valor encapsula:
 * <ul>
 * <li>La ruta del fichero FXML en {@code resources}.</li>
 * <li>La clave del título de ventana en {@code Bundle.properties}.</li>
 * <li>La clave del fichero HTML de ayuda contextual (F1).</li>
 * </ul>
 *
 * <p>
 * El uso de este enum centraliza todas las rutas de navegación, evitando
 * cadenas de texto dispersas por los controladores.
 *
 * @author Damián Quílez Mesa
 * @version 2.0
 * @since 2026
 */
public enum FxmlView {

	/** Pantalla de inicio de sesión. */
	LOGIN {
		@Override
		public String getTitle() {
			return msg("login.title");
		}

		@Override
		public String getFxmlFile() {
			return "/fxml/Login.fxml";
		}

		@Override
		public String getHelpKey() {
			return "login";
		}
	},

	/** Panel principal del Administrador. */
	PANEL_ADMIN {
		@Override
		public String getTitle() {
			return msg("panel.admin.title");
		}

		@Override
		public String getFxmlFile() {
			return "/fxml/PanelAdmin.fxml";
		}

		@Override
		public String getHelpKey() {
			return "panel_admin";
		}
	},

	/** Panel principal del Tutor Docente. */
	PANEL_TUTOR {
		@Override
		public String getTitle() {
			return msg("panel.tutor.title");
		}

		@Override
		public String getFxmlFile() {
			return "/fxml/PanelTutor.fxml";
		}

		@Override
		public String getHelpKey() {
			return "panel_tutor";
		}
	},

	/** Panel principal del Tutor de Empresa. */
	PANEL_TUTOREMPRESA {
		@Override
		public String getTitle() {
			return msg("panel.tutorempresa.title");
		}

		@Override
		public String getFxmlFile() {
			return "/fxml/PanelTutorEmpresa.fxml";
		}

		@Override
		public String getHelpKey() {
			return "panel_tutor_empresa";
		}
	},

	/** Panel principal del Estudiante. */
	PANEL_ESTUDIANTE {
		@Override
		public String getTitle() {
			return msg("panel.estudiante.title");
		}

		@Override
		public String getFxmlFile() {
			return "/fxml/PanelEstudiante.fxml";
		}

		@Override
		public String getHelpKey() {
			return "panel_estudiante";
		}
	},

	/** Pantalla de gestión de usuarios del sistema. */
	GESTION_USUARIOS {
		@Override
		public String getTitle() {
			return msg("usuarios.title");
		}

		@Override
		public String getFxmlFile() {
			return "/fxml/GestionUsuarios.fxml";
		}

		@Override
		public String getHelpKey() {
			return "gestion_usuarios";
		}
	},

	/** Pantalla de gestión de estudiantes. */
	GESTION_ESTUDIANTES {
		@Override
		public String getTitle() {
			return msg("estudiantes.title");
		}

		@Override
		public String getFxmlFile() {
			return "/fxml/GestionEstudiantes.fxml";
		}

		@Override
		public String getHelpKey() {
			return "gestion_estudiantes";
		}
	},

	/** Pantalla de gestión de empresas colaboradoras. */
	GESTION_EMPRESAS {
		@Override
		public String getTitle() {
			return msg("empresas.title");
		}

		@Override
		public String getFxmlFile() {
			return "/fxml/GestionEmpresas.fxml";
		}

		@Override
		public String getHelpKey() {
			return "gestion_empresas";
		}
	},

	/** Pantalla de gestión de tutores de empresa. */
	GESTION_TUTORES_EMPRESA {
		@Override
		public String getTitle() {
			return msg("tutoresempresa.title");
		}

		@Override
		public String getFxmlFile() {
			return "/fxml/GestionTutoresEmpresa.fxml";
		}

		@Override
		public String getHelpKey() {
			return "gestion_tutores_empresa";
		}
	},

	/** Pantalla de gestión de formaciones en empresa. */
	GESTION_FORMACIONES {
		@Override
		public String getTitle() {
			return msg("formaciones.title");
		}

		@Override
		public String getFxmlFile() {
			return "/fxml/GestionFormaciones.fxml";
		}

		@Override
		public String getHelpKey() {
			return "gestion_formaciones";
		}
	},

	/** Pantalla de registro de faltas de asistencia. */
	REGISTRO_FALTAS {
		@Override
		public String getTitle() {
			return msg("faltas.title");
		}

		@Override
		public String getFxmlFile() {
			return "/fxml/RegistroFaltas.fxml";
		}

		@Override
		public String getHelpKey() {
			return "registro_faltas";
		}
	},

	/** Pantalla de calificación de estudiantes (Tutor de Empresa). */
	CALIFICACION {
		@Override
		public String getTitle() {
			return msg("calificacion.title");
		}

		@Override
		public String getFxmlFile() {
			return "/fxml/Calificacion.fxml";
		}

		@Override
		public String getHelpKey() {
			return "calificacion";
		}
	},

	/** Pantalla de valoración de la empresa por el estudiante. */
	VALORACION {
		@Override
		public String getTitle() {
			return msg("valoracion.title");
		}

		@Override
		public String getFxmlFile() {
			return "/fxml/Valoracion.fxml";
		}

		@Override
		public String getHelpKey() {
			return "valoracion";
		}
	},

	/** Pantalla de informes y exportación a PDF. */
	INFORMES {
		@Override
		public String getTitle() {
			return msg("informes.title");
		}

		@Override
		public String getFxmlFile() {
			return "/fxml/Informes.fxml";
		}

		@Override
		public String getHelpKey() {
			return "informes";
		}
	},
	/** Pantalla de edición del perfil propio (todos los perfiles). */
	MI_PERFIL {
		@Override
		public String getTitle() {
			return msg("miperfil.title");
		}

		@Override
		public String getFxmlFile() {
			return "/fxml/MiPerfil.fxml";
		}

		@Override
		public String getHelpKey() {
			return "mi_perfil";
		}
	};

	/**
	 * Título de la ventana para esta vista, leído de {@code Bundle.properties}.
	 *
	 * @return título localizado
	 */
	public abstract String getTitle();

	/**
	 * Ruta del fichero FXML en el classpath.
	 *
	 * @return ruta absoluta al FXML (p.ej. {@code /fxml/Login.fxml})
	 */
	public abstract String getFxmlFile();

	/**
	 * Clave del fichero HTML de ayuda asociado a esta vista (sin extensión). Usada
	 * por {@link com.damianquilezmesa.proyectointermodular.util.HelpManager}.
	 *
	 * @return clave de ayuda (p.ej. {@code "login"}, {@code "gestion_empresas"})
	 */
	public abstract String getHelpKey();

	/**
	 * Carga un texto del {@code Bundle.properties} de la aplicación.
	 *
	 * @param key clave del bundle
	 * @return texto asociado a la clave
	 */
	private static String msg(String key) {
		return ResourceBundle.getBundle("Bundle").getString(key);
	}
}
