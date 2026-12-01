package com.knf.dev.librarymanagementsystem.integration;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.logout;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.knf.dev.librarymanagementsystem.entity.Role;
import com.knf.dev.librarymanagementsystem.entity.User;
import com.knf.dev.librarymanagementsystem.repository.UserRepository;

/**
 * Integración SecurityConfiguration + DaoAuthenticationProvider + UserServiceImpl + UserRepository
 * (H2) + BCrypt, a través de la cadena de filtros de Spring Security. No se renderiza ninguna vista:
 * solo se comprueban redirecciones y el estado de autenticación.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SecurityConfigurationIntegrationTest {

	private static final String EMAIL = "ana@test.com";
	private static final String PASSWORD = "secreta";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private BCryptPasswordEncoder passwordEncoder;

	@BeforeEach
	void usuarioRegistrado() {
		userRepository.save(new User("Ana", "Prueba", EMAIL, passwordEncoder.encode(PASSWORD),
				new ArrayList<>(List.of(new Role("ROLE_USER")))));
	}

	@Nested
	@DisplayName("rutas protegidas")
	class RutasProtegidas {

		@Test
		@DisplayName("un anónimo que pide /books es redirigido al login")
		void books() throws Exception {
			mvc.perform(get("/books")).andExpect(redirectedUrlPattern("**/login"));
		}

		@Test
		@DisplayName("un anónimo que pide una exportación CSV es redirigido al login")
		void exportacion() throws Exception {
			mvc.perform(get("/export/all-book")).andExpect(redirectedUrlPattern("**/login"));
		}

		@Test
		@DisplayName("los recursos estáticos de /css no exigen login")
		void recursosEstaticos() throws Exception {
			mvc.perform(get("/css/no-existe.css")).andExpect(status().isNotFound());
		}
	}

	@Nested
	@DisplayName("login")
	class Login {

		@Test
		@DisplayName("credenciales correctas autentican al usuario guardado en la base de datos")
		void credencialesCorrectas() throws Exception {
			mvc.perform(formLogin("/login").user(EMAIL).password(PASSWORD)).andExpect(authenticated().withUsername(EMAIL));
		}

		@Test
		@DisplayName("el usuario autenticado tiene los roles guardados en la base de datos")
		void roles() throws Exception {
			mvc.perform(formLogin("/login").user(EMAIL).password(PASSWORD)).andExpect(authenticated().withRoles("USER"));
		}

		@Test
		@DisplayName("un login correcto redirige a la raíz")
		void redirigeALaRaiz() throws Exception {
			mvc.perform(formLogin("/login").user(EMAIL).password(PASSWORD)).andExpect(redirectedUrl("/"));
		}

		@Test
		@DisplayName("una contraseña incorrecta no autentica")
		void contrasenaIncorrecta() throws Exception {
			mvc.perform(formLogin("/login").user(EMAIL).password("otra")).andExpect(unauthenticated());
		}

		@Test
		@DisplayName("un usuario inexistente no autentica")
		void usuarioInexistente() throws Exception {
			mvc.perform(formLogin("/login").user("nadie@test.com").password(PASSWORD)).andExpect(unauthenticated());
		}

		@Test
		@DisplayName("un login incorrecto redirige a /login?error")
		void redirigeAError() throws Exception {
			mvc.perform(formLogin("/login").user(EMAIL).password("otra")).andExpect(redirectedUrl("/login?error"));
		}

		@Test
		@DisplayName("frontera: el email distingue mayúsculas y minúsculas")
		void emailEnMayusculas() throws Exception {
			mvc.perform(formLogin("/login").user(EMAIL.toUpperCase()).password(PASSWORD)).andExpect(unauthenticated());
		}
	}

	@Test
	@DisplayName("logout redirige a /login?logout")
	void logoutRedirige() throws Exception {
		mvc.perform(logout()).andExpect(redirectedUrl("/login?logout"));
	}
}
