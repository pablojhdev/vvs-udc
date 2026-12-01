package com.knf.dev.librarymanagementsystem.controller;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import com.knf.dev.librarymanagementsystem.entity.Author;
import com.knf.dev.librarymanagementsystem.service.AuthorService;

/**
 * AuthorController con el servicio simulado. Se comprueba la delegación, el modelo y las
 * redirecciones; no que las vistas existan (frontend fuera de alcance).
 */
class AuthorControllerTest {

	private AuthorService authorService;
	private AuthorController controller;
	private Model model;

	@BeforeEach
	void setUp() {
		authorService = mock(AuthorService.class);
		controller = new AuthorController(authorService);
		model = mock(Model.class);
	}

	private static Page<Author> pagina(int total, Pageable pageable) {
		List<Author> contenido = Collections.nCopies(Math.min(total, pageable.getPageSize()), new Author("A", "d"));
		return new PageImpl<>(contenido, pageable, total);
	}

	private BindingResult resultado(boolean errores) {
		BindingResult result = mock(BindingResult.class);
		when(result.hasErrors()).thenReturn(errores);
		return result;
	}

	@Nested
	@DisplayName("findAllAuthors (paginación)")
	class FindAll {

		@Test
		@DisplayName("sin parámetros pide la primera página de 5")
		void paginaPorDefecto() {
			when(authorService.findPaginated(any())).thenReturn(pagina(0, PageRequest.of(0, 5)));
			controller.findAllAuthors(model, Optional.empty(), Optional.empty());
			verify(authorService).findPaginated(PageRequest.of(0, 5));
		}

		@Test
		@DisplayName("page=3 y size=10 piden el índice 2 con tamaño 10")
		void paginaPedida() {
			when(authorService.findPaginated(any())).thenReturn(pagina(0, PageRequest.of(2, 10)));
			controller.findAllAuthors(model, Optional.of(3), Optional.of(10));
			verify(authorService).findPaginated(PageRequest.of(2, 10));
		}

		@Test
		@DisplayName("con 12 autores en páginas de 5 añade los números de página 1..3")
		void numerosDePagina() {
			when(authorService.findPaginated(any())).thenReturn(pagina(12, PageRequest.of(0, 5)));
			controller.findAllAuthors(model, Optional.empty(), Optional.empty());
			verify(model).addAttribute("pageNumbers", List.of(1, 2, 3));
		}

		@Test
		@DisplayName("frontera: sin autores no añade números de página")
		void sinAutoresNoHayNumeros() {
			when(authorService.findPaginated(any())).thenReturn(pagina(0, PageRequest.of(0, 5)));
			controller.findAllAuthors(model, Optional.empty(), Optional.empty());
			verify(model, never()).addAttribute(eq("pageNumbers"), any());
		}

		@Test
		@DisplayName("añade la página al modelo")
		void paginaEnElModelo() {
			Page<Author> page = pagina(3, PageRequest.of(0, 5));
			when(authorService.findPaginated(any())).thenReturn(page);
			controller.findAllAuthors(model, Optional.empty(), Optional.empty());
			verify(model).addAttribute("authors", page);
		}

		@Test
		@DisplayName("devuelve list-authors")
		void vista() {
			when(authorService.findPaginated(any())).thenReturn(pagina(0, PageRequest.of(0, 5)));
			assertEquals("list-authors", controller.findAllAuthors(model, Optional.empty(), Optional.empty()));
		}

		@Test
		@Tag("bug")
		@DisplayName("frontera: page=0 no debe provocar un error (PageRequest con índice -1)")
		void paginaCeroNoFalla() {
			when(authorService.findPaginated(any())).thenReturn(pagina(0, PageRequest.of(0, 5)));
			assertDoesNotThrow(() -> controller.findAllAuthors(model, Optional.of(0), Optional.empty()));
		}
	}

	@Nested
	@DisplayName("findAuthorById")
	class FindById {

		@Test
		@DisplayName("delega en findAuthorById")
		void delega() {
			when(authorService.findAuthorById(7L)).thenReturn(new Author("X", "d"));
			controller.findAuthorById(7L, model);
			verify(authorService).findAuthorById(7L);
		}

		@Test
		@DisplayName("añade el autor encontrado al modelo")
		void modelo() {
			Author author = new Author("X", "d");
			when(authorService.findAuthorById(7L)).thenReturn(author);
			controller.findAuthorById(7L, model);
			verify(model).addAttribute("author", author);
		}

		@Test
		@DisplayName("devuelve un nombre de vista (la plantilla es frontend, fuera de alcance)")
		void devuelveVista() {
			when(authorService.findAuthorById(7L)).thenReturn(new Author("X", "d"));
			assertFalse(controller.findAuthorById(7L, model).isBlank());
		}
	}

	@Nested
	@DisplayName("showCreateForm")
	class ShowCreate {

		@Test
		@DisplayName("devuelve add-author")
		void vista() {
			assertEquals("add-author", controller.showCreateForm(new Author()));
		}

		@Test
		@DisplayName("no consulta el servicio")
		void noConsulta() {
			controller.showCreateForm(new Author());
			verify(authorService, never()).findAllAuthors();
		}
	}

	@Nested
	@DisplayName("createAuthor")
	class Create {

		@Test
		@DisplayName("sin errores redirige a /authors")
		void ok() {
			assertEquals("redirect:/authors", controller.createAuthor(new Author("A", "d"), resultado(false), model));
		}

		@Test
		@DisplayName("sin errores delega en createAuthor")
		void delega() {
			Author author = new Author("A", "d");
			controller.createAuthor(author, resultado(false), model);
			verify(authorService).createAuthor(author);
		}

		@Test
		@DisplayName("con errores vuelve al formulario")
		void conErrores() {
			assertEquals("add-author", controller.createAuthor(new Author("A", "d"), resultado(true), model));
		}

		@Test
		@DisplayName("con errores no guarda")
		void conErroresNoGuarda() {
			controller.createAuthor(new Author("A", "d"), resultado(true), model);
			verify(authorService, never()).createAuthor(any());
		}
	}

	@Nested
	@DisplayName("showUpdateForm")
	class ShowUpdate {

		@Test
		@DisplayName("devuelve update-author")
		void vista() {
			when(authorService.findAuthorById(1L)).thenReturn(new Author("A", "d"));
			assertEquals("update-author", controller.showUpdateForm(1L, model));
		}

		@Test
		@DisplayName("añade al modelo el autor a editar")
		void modelo() {
			Author author = new Author("A", "d");
			when(authorService.findAuthorById(1L)).thenReturn(author);
			controller.showUpdateForm(1L, model);
			verify(model).addAttribute("author", author);
		}
	}

	@Nested
	@DisplayName("updateAuthor")
	class Update {

		@Test
		@DisplayName("sin errores redirige a /authors")
		void ok() {
			assertEquals("redirect:/authors", controller.updateAuthor(1L, new Author("A", "d"), resultado(false), model));
		}

		@Test
		@DisplayName("sin errores delega en updateAuthor")
		void delega() {
			Author author = new Author("A", "d");
			controller.updateAuthor(1L, author, resultado(false), model);
			verify(authorService).updateAuthor(author);
		}

		@Test
		@DisplayName("con errores fija el id de la ruta en el autor")
		void conErroresFijaId() {
			Author author = new Author("A", "d");
			controller.updateAuthor(9L, author, resultado(true), model);
			assertEquals(9L, author.getId());
		}

		@Test
		@DisplayName("con errores no actualiza")
		void conErroresNoActualiza() {
			controller.updateAuthor(9L, new Author("A", "d"), resultado(true), model);
			verify(authorService, never()).updateAuthor(any());
		}

		@Test
		@DisplayName("con errores vuelve a update-author")
		void conErrores() {
			assertEquals("update-author", controller.updateAuthor(9L, new Author("A", "d"), resultado(true), model));
		}
	}

	@Nested
	@DisplayName("deleteAuthor")
	class Delete {

		@Test
		@DisplayName("redirige a /authors")
		void redirige() {
			assertEquals("redirect:/authors", controller.deleteAuthor(1L, model));
		}

		@Test
		@DisplayName("delega en deleteAuthor con el id de la ruta")
		void delega() {
			controller.deleteAuthor(3L, model);
			verify(authorService).deleteAuthor(3L);
		}
	}
}
