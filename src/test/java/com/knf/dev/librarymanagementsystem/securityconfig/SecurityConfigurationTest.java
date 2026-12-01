package com.knf.dev.librarymanagementsystem.securityconfig;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import com.knf.dev.librarymanagementsystem.service.UserService;

/**
 * SecurityConfiguration con el UserService simulado. La configuración HTTP (rutas protegidas,
 * login y logout) se prueba en SecurityConfigurationIntegrationTest.
 */
class SecurityConfigurationTest {

	private UserService userService;
	private SecurityConfiguration configuration;
	private BCryptPasswordEncoder encoder;

	@BeforeEach
	void setUp() {
		userService = mock(UserService.class);
		configuration = new SecurityConfiguration();
		ReflectionTestUtils.setField(configuration, "userService", userService);
		encoder = configuration.passwordEncoder();
	}

	private void usuarioRegistrado(String email, String password, String role) {
		when(userService.loadUserByUsername(email))
				.thenReturn(User.withUsername(email).password(encoder.encode(password)).authorities(role).build());
	}

	private Authentication autenticar(String email, String password) {
		return configuration.authenticationProvider()
				.authenticate(new UsernamePasswordAuthenticationToken(email, password));
	}

	@Nested
	@DisplayName("passwordEncoder")
	class PasswordEncoder {

		@Test
		@DisplayName("la contraseña original coincide con su codificación")
		void coincide() {
			assertTrue(encoder.matches("Temp123", encoder.encode("Temp123")));
		}

		@Test
		@DisplayName("una contraseña distinta no coincide")
		void distintaNoCoincide() {
			assertFalse(encoder.matches("Temp124", encoder.encode("Temp123")));
		}

		@Test
		@DisplayName("no guarda la contraseña en claro")
		void noEnClaro() {
			assertNotEquals("Temp123", encoder.encode("Temp123"));
		}

		@Test
		@DisplayName("frontera: la contraseña vacía también se codifica y coincide")
		void vacia() {
			assertTrue(encoder.matches("", encoder.encode("")));
		}
	}

	@Nested
	@DisplayName("authenticationProvider")
	class AuthenticationProvider {

		@Test
		@DisplayName("credenciales correctas autentican")
		void credencialesCorrectas() {
			usuarioRegistrado("ana@test.com", "secreta", "ROLE_USER");
			assertTrue(autenticar("ana@test.com", "secreta").isAuthenticated());
		}

		@Test
		@DisplayName("la autenticación lleva los roles del usuario")
		void roles() {
			usuarioRegistrado("ana@test.com", "secreta", "ROLE_ADMIN");
			Set<String> roles = autenticar("ana@test.com", "secreta").getAuthorities().stream()
					.map(GrantedAuthority::getAuthority).collect(Collectors.toSet());
			assertEquals(Set.of("ROLE_ADMIN"), roles);
		}

		@Test
		@DisplayName("una contraseña incorrecta lanza BadCredentialsException")
		void contrasenaIncorrecta() {
			usuarioRegistrado("ana@test.com", "secreta", "ROLE_USER");
			assertThrows(BadCredentialsException.class, () -> autenticar("ana@test.com", "otra"));
		}

		@Test
		@DisplayName("frontera: una contraseña vacía no autentica")
		void contrasenaVacia() {
			usuarioRegistrado("ana@test.com", "secreta", "ROLE_USER");
			assertThrows(BadCredentialsException.class, () -> autenticar("ana@test.com", ""));
		}

		@Test
		@DisplayName("un usuario inexistente no autentica y no revela que no existe")
		void usuarioInexistente() {
			when(userService.loadUserByUsername("nadie@test.com"))
					.thenThrow(new UsernameNotFoundException("Invalid username or password."));
			assertThrows(BadCredentialsException.class, () -> autenticar("nadie@test.com", "secreta"));
		}
	}

	@Nested
	@DisplayName("configure(AuthenticationManagerBuilder)")
	class ConfigureAuthentication {

		@Test
		@DisplayName("registra un DaoAuthenticationProvider")
		void registraDaoAuthenticationProvider() throws Exception {
			AuthenticationManagerBuilder builder = mock(AuthenticationManagerBuilder.class);
			configuration.configure(builder);
			verify(builder).authenticationProvider(any(DaoAuthenticationProvider.class));
		}

		@Test
		@DisplayName("registra un único proveedor")
		void unicoProveedor() throws Exception {
			AuthenticationManagerBuilder builder = mock(AuthenticationManagerBuilder.class);
			configuration.configure(builder);
			verify(builder, times(1)).authenticationProvider(any());
		}
	}
}
