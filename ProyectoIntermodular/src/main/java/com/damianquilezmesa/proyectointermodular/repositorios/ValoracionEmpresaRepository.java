package com.damianquilezmesa.proyectointermodular.repositorios;

import com.damianquilezmesa.proyectointermodular.modelo.ValoracionEmpresa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA para la entidad {@link ValoracionEmpresa}.
 *
 * <p>
 * Proporciona acceso a los datos de valoraciones de empresa realizadas por los
 * estudiantes al finalizar su periodo formativo.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Repository
public interface ValoracionEmpresaRepository extends JpaRepository<ValoracionEmpresa, Long> {

	/**
	 * Busca la valoración correspondiente a una formación concreta.
	 *
	 * @param formacionId identificador de la formación
	 * @return valoración de esa formación, si existe
	 */
	Optional<ValoracionEmpresa> findByFormacionId(Long formacionId);

	/**
	 * Comprueba si ya existe una valoración para la formación indicada.
	 *
	 * @param formacionId identificador de la formación
	 * @return {@code true} si ya existe valoración
	 */
	boolean existsByFormacionId(Long formacionId);

	/**
	 * Recupera todas las valoraciones de formaciones de una empresa concreta.
	 *
	 * @param empresaId identificador de la empresa
	 * @return lista de valoraciones de esa empresa
	 */
	@Query("SELECT v FROM ValoracionEmpresa v WHERE v.formacion.empresa.id = :empresaId")
	List<ValoracionEmpresa> findByEmpresaId(Long empresaId);
}
