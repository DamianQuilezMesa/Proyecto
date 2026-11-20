package com.damianquilezmesa.proyectointermodular.repositorios;

import com.damianquilezmesa.proyectointermodular.modelo.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repositorio JPA para la entidad
 * {@link com.damianquilezmesa.proyectointermodular.modelo.Estudiante}.
 *
 * <p>
 * Gestiona el acceso a datos de los estudiantes, con soporte para filtrar por
 * estado activo y comprobar unicidad de DNI.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Repository
public interface EstudianteRepository extends JpaRepository<Estudiante, Long> {
	List<Estudiante> findByActivoTrue();

	boolean existsByDni(String dni);
}
