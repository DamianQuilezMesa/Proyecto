package com.damianquilezmesa.proyectointermodular.repositorios;

import com.damianquilezmesa.proyectointermodular.modelo.FaltaAsistencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

/**
 * Repositorio JPA para la entidad
 * {@link com.damianquilezmesa.proyectointermodular.modelo.FaltaAsistencia}.
 *
 * <p>
 * Gestiona el acceso a datos de las faltas de asistencia, con soporte para
 * filtrar por formación y comprobar la existencia de una falta en una fecha
 * concreta.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Repository
public interface FaltaAsistenciaRepository extends JpaRepository<FaltaAsistencia, Long> {
	List<FaltaAsistencia> findByFormacionId(Long formacionId);

	boolean existsByFormacionIdAndFecha(Long formacionId, LocalDate fecha);
}
