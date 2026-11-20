package com.damianquilezmesa.proyectointermodular.repositorios;

import com.damianquilezmesa.proyectointermodular.modelo.CursoAcademico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositorio JPA para la entidad
 * {@link com.damianquilezmesa.proyectointermodular.modelo.CursoAcademico}.
 *
 * <p>
 * Gestiona el acceso a datos de los cursos académicos.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Repository
public interface CursoAcademicoRepository extends JpaRepository<CursoAcademico, Long> {
}
