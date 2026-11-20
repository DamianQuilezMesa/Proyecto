package com.damianquilezmesa.proyectointermodular.repositorios;

import com.damianquilezmesa.proyectointermodular.modelo.FormacionEmpresa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA para la entidad
 * {@link com.damianquilezmesa.proyectointermodular.modelo.FormacionEmpresa}.
 *
 * <p>
 * Gestiona el acceso a datos de las formaciones en empresa, con soporte para
 * filtrar por estudiante, tutor de empresa y estado activo.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Repository
public interface FormacionEmpresaRepository extends JpaRepository<FormacionEmpresa, Long> {
	List<FormacionEmpresa> findByEstudianteId(Long estudianteId);

	List<FormacionEmpresa> findByTutorEmpresaId(Long tutorEmpresaId);

	List<FormacionEmpresa> findByActivaTrue();

	Optional<FormacionEmpresa> findByEstudianteIdAndActivaTrue(Long estudianteId);
}
