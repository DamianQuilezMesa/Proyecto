package com.damianquilezmesa.proyectointermodular.config;

import com.damianquilezmesa.proyectointermodular.modelo.*;
import com.damianquilezmesa.proyectointermodular.repositorios.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Inicializador de datos de muestra.
 *
 * <p>
 * Se ejecuta automáticamente al arrancar la aplicación. Solo inserta datos si
 * las tablas están vacías, evitando duplicados en reinicios. Proporciona un
 * conjunto completo de datos para probar todas las funcionalidades del sistema.
 *
 * <p>
 * Credenciales de acceso de prueba:
 * <ul>
 * <li>{@code admin / admin} — Administrador (vía application.properties)</li>
 * <li>{@code profe.luis / profe123} — Tutor docente</li>
 * <li>{@code tempresa.1 / emp123} — Tutor de empresa</li>
 * <li>{@code alumno.1 / alum123} — Estudiante</li>
 * </ul>
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Component
public class DataInitializer implements CommandLineRunner {

	private static final Logger LOG = LoggerFactory.getLogger(DataInitializer.class);

	@Autowired
	private UsuarioRepository usuarioRepo;
	@Autowired
	private EstudianteRepository estudianteRepo;
	@Autowired
	private TutorDocenteRepository tutorDocenteRepo;
	@Autowired
	private TutorEmpresaRepository tutorEmpresaRepo;
	@Autowired
	private EmpresaRepository empresaRepo;
	@Autowired
	private CicloRepository cicloRepo;
	@Autowired
	private GrupoRepository grupoRepo;
	@Autowired
	private CursoAcademicoRepository cursoRepo;
	@Autowired
	private FormacionEmpresaRepository formacionRepo;
	@Autowired
	private FaltaAsistenciaRepository faltaRepo;

	@Override
	public void run(String... args) {
		if (usuarioRepo.count() > 0) {
			LOG.info("[DataInitializer] La base de datos ya tiene datos. Se omite la carga inicial.");
			return;
		}
		LOG.info("[DataInitializer] Base de datos vacía. Insertando datos de muestra...");
		try {
			cargarDatos();
			LOG.info("[DataInitializer] Datos de muestra insertados correctamente.");
		} catch (Exception e) {
			LOG.error("[DataInitializer] Error al insertar datos de muestra: {}", e.getMessage(), e);
		}
	}

	private void cargarDatos() {
		// ── Ciclos ──────────────────────────────────────────────────────────
		Ciclo dam = new Ciclo();
		dam.setCodigo("DAM");
		dam.setNombre("Desarrollo de Aplicaciones Multiplataforma");
		dam.setModalidad("PRESENCIAL");
		Ciclo daw = new Ciclo();
		daw.setCodigo("DAW");
		daw.setNombre("Desarrollo de Aplicaciones Web");
		daw.setModalidad("PRESENCIAL");
		dam = cicloRepo.save(dam);
		daw = cicloRepo.save(daw);

		// ── Curso académico ─────────────────────────────────────────────────
		CursoAcademico curso2526 = new CursoAcademico();
		curso2526.setAnioInicio(2025);
		curso2526.setAnioFin(2026);
		curso2526.setActivo(true);
		CursoAcademico curso2425 = new CursoAcademico();
		curso2425.setAnioInicio(2024);
		curso2425.setAnioFin(2025);
		curso2425.setActivo(false);
		curso2526 = cursoRepo.save(curso2526);
		cursoRepo.save(curso2425);

		// ── Grupos ──────────────────────────────────────────────────────────
		Grupo g2dam = new Grupo();
		g2dam.setCodigo("2VIFC302");
		g2dam.setNumCurso(2);
		g2dam.setCiclo(dam);
		Grupo g1dam = new Grupo();
		g1dam.setCodigo("1VIFC302");
		g1dam.setNumCurso(1);
		g1dam.setCiclo(dam);
		g2dam = grupoRepo.save(g2dam);
		g1dam = grupoRepo.save(g1dam);

		// ── Tutores docentes ────────────────────────────────────────────────
		TutorDocente td1 = new TutorDocente();
		td1.setNombreUsuario("profe.luis");
		td1.setPassword("profe123");
		td1.setNombre("Luis");
		td1.setApellidos("de Blas Blazquez");
		td1.setEmail("luisdbb@educastur.org");
		td1.setTelefono("985000002");
		td1.setRol(Usuario.Rol.TUTOR);
		td1.setActivo(true);
		td1.setEspecialidad("Programación");
		td1.setGrupo(g2dam);
		td1.setCursoAcademico(curso2526);

		TutorDocente td2 = new TutorDocente();
		td2.setNombreUsuario("profe.ana");
		td2.setPassword("profe123");
		td2.setNombre("Ana");
		td2.setApellidos("Martínez López");
		td2.setEmail("ana.martinez@centro.es");
		td2.setTelefono("985000003");
		td2.setRol(Usuario.Rol.TUTOR);
		td2.setActivo(true);
		td2.setEspecialidad("Acceso a Datos");
		td2.setGrupo(g2dam);
		td2.setCursoAcademico(curso2526);

		td1 = tutorDocenteRepo.save(td1);
		td2 = tutorDocenteRepo.save(td2);

		// ── Empresas ────────────────────────────────────────────────────────
		Empresa e1 = new Empresa();
		e1.setNombre("ACME Software S.L.");
		e1.setCif("B11111111");
		e1.setDireccion("C/ Ejemplo 1, Gijón");
		e1.setTelefono("985111222");
		e1.setEmail("rrhh@acme.es");
		e1.setSector("Desarrollo Software");
		e1.setActiva(true);
		Empresa e2 = new Empresa();
		e2.setNombre("GlobalTec Asturias S.A.");
		e2.setCif("A22222222");
		e2.setDireccion("Parque Tec. Gijón");
		e2.setTelefono("985333444");
		e2.setEmail("rrhh@globaltec.es");
		e2.setSector("Consultoría TI");
		e2.setActiva(true);
		Empresa e3 = new Empresa();
		e3.setNombre("Datos del Norte S.L.");
		e3.setCif("B33333333");
		e3.setDireccion("Av. Portugal, Oviedo");
		e3.setTelefono("985555666");
		e3.setEmail("info@datosnorte.es");
		e3.setSector("Big Data");
		e3.setActiva(true);
		e1 = empresaRepo.save(e1);
		e2 = empresaRepo.save(e2);
		e3 = empresaRepo.save(e3);

		// ── Tutores de empresa ──────────────────────────────────────────────
		TutorEmpresa te1 = new TutorEmpresa();
		te1.setNombreUsuario("tempresa.1");
		te1.setPassword("emp123");
		te1.setNombre("Carlos");
		te1.setApellidos("Pérez García");
		te1.setEmail("carlos@acme.es");
		te1.setTelefono("985111222");
		te1.setRol(Usuario.Rol.TUTOR_EMPRESA);
		te1.setActivo(true);
		te1.setCargo("Jefe de proyecto");
		te1.setEmpresa(e1);

		TutorEmpresa te2 = new TutorEmpresa();
		te2.setNombreUsuario("tempresa.2");
		te2.setPassword("emp123");
		te2.setNombre("Marta");
		te2.setApellidos("Gómez Ruiz");
		te2.setEmail("marta@globaltec.es");
		te2.setTelefono("985333444");
		te2.setRol(Usuario.Rol.TUTOR_EMPRESA);
		te2.setActivo(true);
		te2.setCargo("Analista programador");
		te2.setEmpresa(e2);

		TutorEmpresa te3 = new TutorEmpresa();
		te3.setNombreUsuario("tempresa.3");
		te3.setPassword("emp123");
		te3.setNombre("Rodrigo");
		te3.setApellidos("Álvarez Menéndez");
		te3.setEmail("rodrigo@datosnorte.es");
		te3.setTelefono("985555667");
		te3.setRol(Usuario.Rol.TUTOR_EMPRESA);
		te3.setActivo(true);
		te3.setCargo("Data Engineer");
		te3.setEmpresa(e3);

		te1 = tutorEmpresaRepo.save(te1);
		te2 = tutorEmpresaRepo.save(te2);
		tutorEmpresaRepo.save(te3);

		// ── Estudiantes ─────────────────────────────────────────────────────
		Estudiante est1 = new Estudiante();
		est1.setNombreUsuario("alumno.1");
		est1.setPassword("alum123");
		est1.setNombre("Damián");
		est1.setApellidos("Quílez Mesa");
		est1.setEmail("damian@alumnos.es");
		est1.setTelefono("985555111");
		est1.setRol(Usuario.Rol.ESTUDIANTE);
		est1.setActivo(true);
		est1.setDni("71234567A");
		est1.setFechaNacimiento(LocalDate.of(2003, 4, 12));
		est1.setGrupo(g2dam);
		est1.setCursoAcademico(curso2526);

		Estudiante est2 = new Estudiante();
		est2.setNombreUsuario("alumno.2");
		est2.setPassword("alum123");
		est2.setNombre("Lucía");
		est2.setApellidos("Fernández Sanz");
		est2.setEmail("lucia@alumnos.es");
		est2.setTelefono("985555222");
		est2.setRol(Usuario.Rol.ESTUDIANTE);
		est2.setActivo(true);
		est2.setDni("71234568B");
		est2.setFechaNacimiento(LocalDate.of(2003, 7, 22));
		est2.setGrupo(g2dam);
		est2.setCursoAcademico(curso2526);

		Estudiante est3 = new Estudiante();
		est3.setNombreUsuario("alumno.3");
		est3.setPassword("alum123");
		est3.setNombre("Pablo");
		est3.setApellidos("Rodríguez León");
		est3.setEmail("pablo@alumnos.es");
		est3.setTelefono("985555333");
		est3.setRol(Usuario.Rol.ESTUDIANTE);
		est3.setActivo(true);
		est3.setDni("71234569C");
		est3.setFechaNacimiento(LocalDate.of(2004, 1, 5));
		est3.setGrupo(g1dam);
		est3.setCursoAcademico(curso2526);

		est1 = estudianteRepo.save(est1);
		est2 = estudianteRepo.save(est2);
		estudianteRepo.save(est3);

		// ── Formaciones ─────────────────────────────────────────────────────
		FormacionEmpresa fe1 = new FormacionEmpresa();
		fe1.setEstudiante(est1);
		fe1.setEmpresa(e1);
		fe1.setTutorEmpresa(te1);
		fe1.setTutorDocente(td1);
		fe1.setFechaInicio(LocalDate.of(2026, 3, 1));
		fe1.setFechaFin(LocalDate.of(2026, 6, 15));
		fe1.setPeriodo(FormacionEmpresa.Periodo.ORDINARIO);
		fe1.setActiva(true);
		fe1.setObservaciones("Formación en curso - Desarrollo backend Java");

		FormacionEmpresa fe2 = new FormacionEmpresa();
		fe2.setEstudiante(est2);
		fe2.setEmpresa(e2);
		fe2.setTutorEmpresa(te2);
		fe2.setTutorDocente(td2);
		fe2.setFechaInicio(LocalDate.of(2026, 3, 1));
		fe2.setFechaFin(LocalDate.of(2026, 6, 15));
		fe2.setPeriodo(FormacionEmpresa.Periodo.ORDINARIO);
		fe2.setActiva(true);
		fe2.setObservaciones("Formación en curso - Análisis de datos");

		fe1 = formacionRepo.save(fe1);
		fe2 = formacionRepo.save(fe2);

		// ── Faltas de asistencia ────────────────────────────────────────────
		FaltaAsistencia fa1 = new FaltaAsistencia();
		fa1.setFormacion(fe1);
		fa1.setFecha(LocalDate.of(2026, 3, 15));
		fa1.setTipoFalta(FaltaAsistencia.TipoFalta.ENFERMEDAD);
		fa1.setJustificada(false);
		fa1.setObservaciones("Pendiente de justificar");

		FaltaAsistencia fa2 = new FaltaAsistencia();
		fa2.setFormacion(fe1);
		fa2.setFecha(LocalDate.of(2026, 4, 2));
		fa2.setTipoFalta(FaltaAsistencia.TipoFalta.EXAMEN);
		fa2.setJustificada(true);
		fa2.setObservaciones("Examen teórico del ciclo");

		FaltaAsistencia fa3 = new FaltaAsistencia();
		fa3.setFormacion(fe2);
		fa3.setFecha(LocalDate.of(2026, 3, 20));
		fa3.setTipoFalta(FaltaAsistencia.TipoFalta.DEBER_INEXCUSABLE);
		fa3.setJustificada(true);
		fa3.setObservaciones("Cita médica justificada");

		faltaRepo.save(fa1);
		faltaRepo.save(fa2);
		faltaRepo.save(fa3);
	}
}
