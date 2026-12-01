package com.knf.dev.librarymanagementsystem;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import com.knf.dev.librarymanagementsystem.entity.Book;
import com.knf.dev.librarymanagementsystem.entity.User;
import com.knf.dev.librarymanagementsystem.repository.UserRepository;
import com.knf.dev.librarymanagementsystem.service.BookService;

@SpringBootTest
class ApplicationTests {

	@Autowired
	private ApplicationContext context;

	@Test
	void contextLoads() {
		assertNotNull(context);
	}

	/** El CommandLineRunner de datos iniciales, con sus dependencias simuladas. */
	@Nested
	@DisplayName("initialCreate")
	class InitialCreate {

		private final BookService bookService = mock(BookService.class);
		private final UserRepository userRepository = mock(UserRepository.class);
		private final BCryptPasswordEncoder passwordEncoder = mock(BCryptPasswordEncoder.class);

		private void ejecutar() throws Exception {
			Application application = new Application();
			ReflectionTestUtils.setField(application, "bookService", bookService);
			ReflectionTestUtils.setField(application, "userRepository", userRepository);
			ReflectionTestUtils.setField(application, "passwordEncoder", passwordEncoder);
			when(passwordEncoder.encode("Temp123")).thenReturn("codificada");
			application.initialCreate().run();
		}

		@Test
		@DisplayName("crea los tres libros de ejemplo")
		void creaTresLibros() throws Exception {
			ejecutar();
			verify(bookService, times(3)).createBook(any(Book.class));
		}

		@Test
		@DisplayName("guarda el usuario admin@admin.in")
		void guardaElAdmin() throws Exception {
			ejecutar();
			verify(userRepository).save(argThat((User u) -> "admin@admin.in".equals(u.getEmail())));
		}

		@Test
		@DisplayName("guarda la contraseña del admin codificada, no en claro")
		void contrasenaCodificada() throws Exception {
			ejecutar();
			verify(userRepository).save(argThat((User u) -> "codificada".equals(u.getPassword())));
		}

		@Test
		@DisplayName("el admin tiene el rol ROLE_ADMIN")
		void rolAdmin() throws Exception {
			ejecutar();
			verify(userRepository).save(argThat((User u) -> u.getRoles().stream().anyMatch(r -> "ROLE_ADMIN".equals(r.getName()))));
		}
	}
}
