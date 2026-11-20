package com.damianquilezmesa.proyectointermodular.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Credenciales del administrador, leídas desde application.properties bajo el
 * prefijo "admin".
 *
 * <pre>
 *   admin.username=admin
 *   admin.password=admin
 * </pre>
 *
 * @author Damián Quílez Mesa
 * @version 1.0
 * @since 2026
 */
@Component
@ConfigurationProperties(prefix = "admin")
public class AdminProperties {

	private String username;
	private String password;

	public String getUsername() {
		return username;
	}

	public void setUsername(String u) {
		this.username = u;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String p) {
		this.password = p;
	}
}
