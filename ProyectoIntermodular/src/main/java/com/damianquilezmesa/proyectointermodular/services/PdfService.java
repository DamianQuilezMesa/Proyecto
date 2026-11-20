package com.damianquilezmesa.proyectointermodular.services;

import com.damianquilezmesa.proyectointermodular.modelo.*;
import com.damianquilezmesa.proyectointermodular.repositorios.ValoracionEmpresaRepository;
import com.damianquilezmesa.proyectointermodular.services.FaltaAsistenciaService;
import com.lowagie.text.*;
import java.time.LocalDateTime;
import com.lowagie.text.Font;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Servicio de generación de informes PDF.
 *
 * <p>
 * Proporciona dos tipos de informes exportables:
 * <ol>
 * <li><b>Informe individual de seguimiento:</b> ficha completa de una formación
 * (datos del estudiante, empresa, tutores, faltas de asistencia y
 * calificación). Accesible desde cualquier perfil con permisos sobre la
 * formación.</li>
 * <li><b>Resumen de grupo del tutor docente:</b> tabla consolidada de todos los
 * estudiantes del tutor activo, con empresa asignada, fechas, número de faltas
 * y calificación. Solo accesible para el Tutor Docente y el Administrador.</li>
 * </ol>
 *
 * <p>
 * Los PDF se generan con
 * <a href="https://github.com/LibrePDF/OpenPDF">OpenPDF</a> y se guardan en una
 * carpeta temporal del sistema antes de abrirse con el visor predeterminado del
 * sistema operativo.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 * @see FaltaAsistenciaService
 */
@Service
public class PdfService {

	// Paleta corporativa (guía de estilos §5.3)
	private static final Color AZUL = new Color(0x15, 0x65, 0xC0);
	private static final Color AZUL_CLARO = new Color(0xBB, 0xDE, 0xFB);
	private static final Color VERDE = new Color(0x2E, 0x7D, 0x32);
	private static final Color ROJO = new Color(0xC6, 0x28, 0x28);
	private static final Color GRIS = new Color(0xF5, 0xF9, 0xFE);
	private static final Color NEGRO = new Color(0x22, 0x22, 0x22);
	private static final Color BLANCO = Color.WHITE;

	private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	@Autowired
	private FaltaAsistenciaService faltaService;
	@Autowired
	private ValoracionEmpresaRepository valoracionRepo;

	//  Fuentes 
	private Font fTitulo() {
		return new Font(Font.HELVETICA, 18, Font.BOLD, AZUL);
	}

	private Font fSeccion() {
		return new Font(Font.HELVETICA, 11, Font.BOLD, BLANCO);
	}

	private Font fCampo() {
		return new Font(Font.HELVETICA, 9, Font.BOLD, NEGRO);
	}

	private Font fValor() {
		return new Font(Font.HELVETICA, 9, Font.NORMAL, NEGRO);
	}

	private Font fPie() {
		return new Font(Font.HELVETICA, 8, Font.ITALIC, Color.GRAY);
	}

	private Font fTabHead() {
		return new Font(Font.HELVETICA, 9, Font.BOLD, BLANCO);
	}

	private Font fTabCell() {
		return new Font(Font.HELVETICA, 9, Font.NORMAL, NEGRO);
	}

	private Font fCalif() {
		return new Font(Font.HELVETICA, 14, Font.BOLD, VERDE);
	}

	private Font fCalifPend() {
		return new Font(Font.HELVETICA, 14, Font.BOLD, ROJO);
	}

	/**
	 * Genera el informe de seguimiento individual de una formación en empresa.
	 *
	 * <p>
	 * El informe incluye:
	 * <ul>
	 * <li>Datos del estudiante (nombre, DNI, email, usuario)</li>
	 * <li>Datos de la empresa (nombre, CIF, dirección, sector)</li>
	 * <li>Tutor de empresa y tutor docente con sus datos de contacto</li>
	 * <li>Fechas de inicio y fin, periodo (ordinario/extraordinario)</li>
	 * <li>Resumen de faltas de asistencia (total, justificadas, sin
	 * justificar)</li>
	 * <li>Calificación final (o indicación de pendiente)</li>
	 * <li>Valoración del estudiante sobre la empresa (si existe)</li>
	 * </ul>
	 *
	 * @param fe formación de la que se genera el informe
	 * @return {@code File} con el PDF generado en el directorio temporal
	 * @throws Exception si ocurre un error en la escritura del PDF
	 */
	public File generarInformeIndividual(FormacionEmpresa fe) throws Exception {
		File carpeta = getCarpetaInformes();
		String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
		String nombreEstudiante = fe.getEstudiante() != null ? fe.getEstudiante().getNombreCompleto().replace(" ", "_")
				: "estudiante";
		File out = new File(carpeta, "seguimiento_" + nombreEstudiante + "_" + timestamp + ".pdf");

		Document doc = new Document(PageSize.A4, 50, 50, 60, 60);
		PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(out));
		agregarMarcaAgua(writer, "INFORME DE SEGUIMIENTO");
		doc.open();

		//  Cabecera 
		cabecera(doc, "Informe de Seguimiento Individual", "Formación en Empresa · " + fe.getEmpresa().getNombre());

		//  Estudiante
		doc.add(bloqueSeccion("DATOS DEL ESTUDIANTE"));
		PdfPTable t1 = tablaDobleColumna();
		Estudiante est = fe.getEstudiante();
		addFila(t1, "Nombre completo:", est.getNombreCompleto());
		addFila(t1, "DNI:", est.getDni() != null ? est.getDni() : "—");
		addFila(t1, "Email:", est.getEmail());
		addFila(t1, "Usuario:", est.getNombreUsuario());
		doc.add(t1);

		//  Empresa 
		doc.add(bloqueSeccion("DATOS DE LA EMPRESA"));
		PdfPTable t2 = tablaDobleColumna();
		Empresa emp = fe.getEmpresa();
		addFila(t2, "Razón social:", emp.getNombre());
		addFila(t2, "CIF:", emp.getCif());
		addFila(t2, "Dirección:", emp.getDireccion() != null ? emp.getDireccion() : "—");
		addFila(t2, "Sector:", emp.getSector() != null ? emp.getSector() : "—");
		addFila(t2, "Teléfono:", emp.getTelefono() != null ? emp.getTelefono() : "—");
		addFila(t2, "Email empresa:", emp.getEmail() != null ? emp.getEmail() : "—");
		doc.add(t2);

		//  Tutores 
		doc.add(bloqueSeccion("TUTORES ASIGNADOS"));
		PdfPTable t3 = tablaDobleColumna();
		TutorEmpresa te = fe.getTutorEmpresa();
		TutorDocente td = fe.getTutorDocente();
		addFila(t3, "Tutor de empresa:", te.getNombreCompleto());
		addFila(t3, "Email tutor empresa:", te.getEmail());
		addFila(t3, "Tutor docente (centro):", td.getNombreCompleto());
		addFila(t3, "Email tutor docente:", td.getEmail());
		doc.add(t3);

		//  Periodo 
		doc.add(bloqueSeccion("PERÍODO FORMATIVO"));
		PdfPTable t4 = tablaDobleColumna();
		addFila(t4, "Fecha de inicio:", fe.getFechaInicio() != null ? fe.getFechaInicio().format(FMT) : "—");
		addFila(t4, "Fecha de fin:", fe.getFechaFin() != null ? fe.getFechaFin().format(FMT) : "—");
		addFila(t4, "Período:", fe.getPeriodo() != null ? fe.getPeriodo().name() : "—");
		addFila(t4, "Estado:", fe.isActiva() ? "En curso" : "Finalizada");
		doc.add(t4);

		//  Faltas
		doc.add(bloqueSeccion("FALTAS DE ASISTENCIA"));
		List<FaltaAsistencia> faltas = faltaService.listarPorFormacion(fe.getId());
		long justificadas = faltas.stream().filter(FaltaAsistencia::isJustificada).count();
		long sinJustificar = faltas.size() - justificadas;
		PdfPTable t5 = tablaDobleColumna();
		addFila(t5, "Total de faltas:", String.valueOf(faltas.size()));
		addFila(t5, "Faltas justificadas:", String.valueOf(justificadas));
		addFila(t5, "Sin justificar:", String.valueOf(sinJustificar));
		doc.add(t5);

		if (!faltas.isEmpty()) {
			doc.add(Chunk.NEWLINE);
			PdfPTable tFaltas = new PdfPTable(new float[] { 3, 3, 2, 4 });
			tFaltas.setWidthPercentage(100);
			for (String h : new String[] { "Fecha", "Tipo", "Justificada", "Observaciones" })
				tFaltas.addCell(celdaCabecera(h));
			for (FaltaAsistencia fa : faltas) {
				tFaltas.addCell(celdaDato(fa.getFecha() != null ? fa.getFecha().format(FMT) : "—"));
				tFaltas.addCell(celdaDato(fa.getTipoFalta() != null ? fa.getTipoFalta().name() : "—"));
				tFaltas.addCell(celdaDato(fa.isJustificada() ? "Sí" : "No"));
				tFaltas.addCell(celdaDato(fa.getObservaciones() != null ? fa.getObservaciones() : ""));
			}
			doc.add(tFaltas);
		}

		//  Calificación 
		doc.add(bloqueSeccion("CALIFICACIÓN FINAL"));
		Paragraph pCalif = new Paragraph();
		if (fe.getCalificacion() != null) {
			pCalif.add(new Chunk("  " + fe.getCalificacion().toPlainString() + " / 10.00", fCalif()));
		} else {
			pCalif.add(new Chunk("  Pendiente de calificación", fCalifPend()));
		}
		pCalif.setSpacingBefore(4);
		doc.add(pCalif);
		if (fe.getObservaciones() != null && !fe.getObservaciones().isBlank()) {
			doc.add(new Paragraph("Observaciones: " + fe.getObservaciones(), fValor()));
		}

		//  Valoración del estudiante 
		Optional<ValoracionEmpresa> valorOpt = valoracionRepo.findByFormacionId(fe.getId());
		doc.add(bloqueSeccion("VALORACIÓN DEL ESTUDIANTE SOBRE LA EMPRESA"));
		if (valorOpt.isPresent()) {
			ValoracionEmpresa v = valorOpt.get();
			PdfPTable tv = tablaDobleColumna();
			addFila(tv, "Organización y ambiente:", v.getNotaOrganizacion() + " / 5");
			addFila(tv, "Aprendizaje obtenido:", v.getNotaAprendizaje() + " / 5");
			addFila(tv, "Trato recibido:", v.getNotaTrato() + " / 5");
			addFila(tv, "Satisfacción general:", v.getNotaSatisfaccion() + " / 5");
			addFila(tv, "Media total:", v.getMediaTotal() + " / 5.0");
			doc.add(tv);
			if (v.getComentario() != null && !v.getComentario().isBlank()) {
				doc.add(new Paragraph("Comentario: " + v.getComentario(), fValor()));
			}
		} else {
			doc.add(new Paragraph("  El estudiante aún no ha enviado su valoración.", fValor()));
		}

		// Pie 
		pie(doc);
		doc.close();
		return out;
	}

	/**
	 * Genera el informe resumen del grupo de un tutor docente.
	 *
	 * <p>
	 * El informe lista, en formato tabla, todos los estudiantes de las formaciones
	 * proporcionadas con los datos más relevantes: nombre del estudiante, empresa,
	 * fechas, número total de faltas (distinguiendo justificadas y sin justificar)
	 * y calificación.
	 *
	 * @param formaciones lista de formaciones del tutor docente
	 * @param tutorNombre nombre completo del tutor docente (para la cabecera)
	 * @return {@code File} con el PDF generado en el directorio temporal
	 * @throws Exception si ocurre un error en la escritura del PDF
	 */
	public File generarResumenGrupo(List<FormacionEmpresa> formaciones, String tutorNombre) throws Exception {
		File carpeta = getCarpetaInformes();
		String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
		String nombreTutorFich = tutorNombre.replace(" ", "_");
		File out = new File(carpeta, "resumen_grupo_" + nombreTutorFich + "_" + timestamp + ".pdf");

		Document doc = new Document(PageSize.A4.rotate(), 36, 36, 55, 50);
		PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(out));
		agregarMarcaAgua(writer, "RESUMEN GRUPO");
		doc.open();

		cabecera(doc, "Resumen de Formaciones en Empresa — Grupo", "Tutor Docente: " + tutorNombre);

		//  Tabla de formaciones 
		PdfPTable tabla = new PdfPTable(new float[] { 3.5f, 3f, 1.8f, 1.8f, 1.2f, 1.2f, 1.5f });
		tabla.setWidthPercentage(100);
		tabla.setSpacingBefore(10);

		for (String h : new String[] { "Estudiante", "Empresa", "Inicio", "Fin", "Faltas", "Justif.", "Calif." })
			tabla.addCell(celdaCabecera(h));

		boolean par = false;
		for (FormacionEmpresa fe : formaciones) {
			List<FaltaAsistencia> faltas = faltaService.listarPorFormacion(fe.getId());
			long justif = faltas.stream().filter(FaltaAsistencia::isJustificada).count();

			Color fondo = par ? GRIS : BLANCO;
			tabla.addCell(celdaColor(fe.getEstudiante().getNombreCompleto(), fondo));
			tabla.addCell(celdaColor(fe.getEmpresa().getNombre(), fondo));
			tabla.addCell(celdaColor(fe.getFechaInicio() != null ? fe.getFechaInicio().format(FMT) : "—", fondo));
			tabla.addCell(celdaColor(fe.getFechaFin() != null ? fe.getFechaFin().format(FMT) : "—", fondo));
			tabla.addCell(celdaColor(String.valueOf(faltas.size()), fondo));
			tabla.addCell(celdaColor(String.valueOf(justif), fondo));
			tabla.addCell(
					celdaColor(fe.getCalificacion() != null ? fe.getCalificacion().toPlainString() : "Pdte.", fondo));
			par = !par;
		}
		doc.add(tabla);

		//  Estadísticas rápidas 
		doc.add(Chunk.NEWLINE);
		doc.add(bloqueSeccion("ESTADÍSTICAS DEL GRUPO"));
		PdfPTable stats = tablaDobleColumna();
		long calificados = formaciones.stream().filter(f -> f.getCalificacion() != null).count();
		long totalFaltas = formaciones.stream().mapToLong(f -> faltaService.listarPorFormacion(f.getId()).size()).sum();
		addFila(stats, "Total de formaciones:", String.valueOf(formaciones.size()));
		addFila(stats, "Formaciones activas:",
				String.valueOf(formaciones.stream().filter(FormacionEmpresa::isActiva).count()));
		addFila(stats, "Calificaciones registradas:", calificados + " / " + formaciones.size());
		addFila(stats, "Total de faltas registradas:", String.valueOf(totalFaltas));
		doc.add(stats);

		pie(doc);
		doc.close();
		return out;
	}

	//  Helpers privados

	/**
	 * Devuelve (y crea si no existe) la carpeta {@code informes/} dentro del
	 * directorio de trabajo del proyecto donde se almacenan los PDF generados.
	 *
	 * <p>
	 * La carpeta se crea en el directorio de ejecución de la JVM
	 * ({@code user.dir}), que en un proyecto Maven es la raíz del proyecto. La ruta
	 * resultante es: {@code <raiz_proyecto>/informes/}.
	 *
	 * @return objeto {@link File} apuntando a la carpeta de informes
	 */
	private File getCarpetaInformes() {
		File carpeta = new File(System.getProperty("user.dir"), "informes");
		if (!carpeta.exists()) {
			carpeta.mkdirs();
		}
		return carpeta;
	}

	private void cabecera(Document doc, String titulo, String subtitulo) throws Exception {
		PdfPTable header = new PdfPTable(1);
		header.setWidthPercentage(100);
		PdfPCell cell = new PdfPCell();
		cell.setBackgroundColor(AZUL);
		cell.setPadding(12);
		cell.setBorder(Rectangle.NO_BORDER);
		Paragraph p = new Paragraph(titulo + "\n", fTitulo());
		p.getFont().setColor(BLANCO);
		p.add(new Chunk(subtitulo, new Font(Font.HELVETICA, 10, Font.NORMAL, AZUL_CLARO)));
		cell.addElement(p);
		header.addCell(cell);
		doc.add(header);
		doc.add(new Paragraph(" "));
	}

	private PdfPTable bloqueSeccion(String texto) {
		PdfPTable t = new PdfPTable(1);
		t.setWidthPercentage(100);
		t.setSpacingBefore(8);
		PdfPCell c = new PdfPCell(new Phrase(texto, fSeccion()));
		c.setBackgroundColor(AZUL);
		c.setPadding(5);
		c.setBorder(Rectangle.NO_BORDER);
		t.addCell(c);
		return t;
	}

	private PdfPTable tablaDobleColumna() throws Exception {
		PdfPTable t = new PdfPTable(new float[] { 2, 4 });
		t.setWidthPercentage(100);
		return t;
	}

	private void addFila(PdfPTable t, String campo, String valor) {
		PdfPCell c1 = new PdfPCell(new Phrase(campo, fCampo()));
		c1.setBackgroundColor(GRIS);
		c1.setPadding(4);
		c1.setBorder(Rectangle.BOX);
		c1.setBorderColor(new Color(0xE0, 0xE0, 0xE0));
		PdfPCell c2 = new PdfPCell(new Phrase(valor != null ? valor : "—", fValor()));
		c2.setPadding(4);
		c2.setBorder(Rectangle.BOX);
		c2.setBorderColor(new Color(0xE0, 0xE0, 0xE0));
		t.addCell(c1);
		t.addCell(c2);
	}

	private PdfPCell celdaCabecera(String texto) {
		PdfPCell c = new PdfPCell(new Phrase(texto, fTabHead()));
		c.setBackgroundColor(AZUL);
		c.setPadding(5);
		c.setBorder(Rectangle.NO_BORDER);
		c.setHorizontalAlignment(Element.ALIGN_CENTER);
		return c;
	}

	private PdfPCell celdaDato(String texto) {
		PdfPCell c = new PdfPCell(new Phrase(texto, fTabCell()));
		c.setPadding(4);
		c.setBorder(Rectangle.BOX);
		c.setBorderColor(new Color(0xE0, 0xE0, 0xE0));
		return c;
	}

	private PdfPCell celdaColor(String texto, Color fondo) {
		PdfPCell c = new PdfPCell(new Phrase(texto, fTabCell()));
		c.setBackgroundColor(fondo);
		c.setPadding(4);
		c.setBorder(Rectangle.BOX);
		c.setBorderColor(new Color(0xE0, 0xE0, 0xE0));
		return c;
	}

	private void pie(Document doc) throws Exception {
		doc.add(Chunk.NEWLINE);
		Paragraph p = new Paragraph("Generado por: Sistema de Gestión de Formaciones en Empresa · CIFP La Laboral · "
				+ java.time.LocalDate.now().format(FMT), fPie());
		p.setAlignment(Element.ALIGN_CENTER);
		doc.add(p);
	}

	private void agregarMarcaAgua(PdfWriter writer, String texto) {
		writer.setPageEvent(new PdfPageEventHelper() {
			@Override
			public void onEndPage(PdfWriter w, Document d) {
				try {
					PdfContentByte cb = w.getDirectContentUnder();
					cb.saveState();
					cb.setColorFill(new Color(0xE3, 0xF2, 0xFD));
					cb.beginText();
					cb.setFontAndSize(BaseFont.createFont(), 48);
					cb.showTextAligned(Element.ALIGN_CENTER, texto, d.getPageSize().getWidth() / 2,
							d.getPageSize().getHeight() / 2, 45);
					cb.endText();
					cb.restoreState();
				} catch (Exception ignored) {
				}
			}
		});
	}
}
