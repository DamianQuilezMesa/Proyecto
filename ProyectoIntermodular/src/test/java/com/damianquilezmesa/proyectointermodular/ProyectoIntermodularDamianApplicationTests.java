package com.damianquilezmesa.proyectointermodular;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Smoke test del arranque del contexto de Spring Boot.
 *
 * @author Damian Quilez Mesa
 * @since 2026
 */
@SpringBootTest
class ProyectoIntermodularDamianApplicationTests {

    /** Verifica que el contexto de Spring se carga sin errores. */
    @Test
    void contextLoads() {
        // Si no hay excepción al arrancar el contexto, el test pasa.
    }
}
