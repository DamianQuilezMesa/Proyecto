package com.damianquilezmesa.proyectointermodular.repositorios;

import com.damianquilezmesa.proyectointermodular.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Repositorio JPA para la entidad
 * {@link com.damianquilezmesa.proyectointermodular.modelo.Usuario}.
 *
 * <p>
 * Gestiona el acceso a datos de todos los usuarios del sistema, incluyendo
 * búsqueda por nombre de usuario y comprobación de unicidad.
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
	Optional<Usuario> findByNombreUsuario(String nombreUsuario);

	boolean existsByNombreUsuario(String nombreUsuario);

	boolean existsByEmail(String email);
}
