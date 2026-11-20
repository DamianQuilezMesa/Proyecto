package com.damianquilezmesa.proyectointermodular.repositorios;

import com.damianquilezmesa.proyectointermodular.modelo.TutorDocente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repositorio JPA para la entidad
 * {@link com.damianquilezmesa.proyectointermodular.modelo.TutorDocente}.
 *
 * <p>
 * Gestiona el acceso a datos de los tutores docentes, con soporte para filtrar
 * por estado activo.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Repository
public interface TutorDocenteRepository extends JpaRepository<TutorDocente, Long> {
	List<TutorDocente> findByActivoTrue();
}
