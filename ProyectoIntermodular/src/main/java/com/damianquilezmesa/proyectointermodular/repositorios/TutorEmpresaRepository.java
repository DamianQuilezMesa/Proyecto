package com.damianquilezmesa.proyectointermodular.repositorios;

import com.damianquilezmesa.proyectointermodular.modelo.TutorEmpresa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repositorio JPA para la entidad
 * {@link com.damianquilezmesa.proyectointermodular.modelo.TutorEmpresa}.
 *
 * <p>
 * Gestiona el acceso a datos de los tutores de empresa, con soporte para
 * filtrar por empresa y por estado activo.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Repository
public interface TutorEmpresaRepository extends JpaRepository<TutorEmpresa, Long> {
	List<TutorEmpresa> findByEmpresaId(Long empresaId);

	List<TutorEmpresa> findByActivoTrue();
}
