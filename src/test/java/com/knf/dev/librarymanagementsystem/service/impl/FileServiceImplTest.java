package com.knf.dev.librarymanagementsystem.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletResponse;

import com.knf.dev.librarymanagementsystem.entity.Author;
import com.knf.dev.librarymanagementsystem.entity.Book;
import com.knf.dev.librarymanagementsystem.entity.Category;
import com.knf.dev.librarymanagementsystem.entity.Publisher;
import com.knf.dev.librarymanagementsystem.exception.NotFoundException;
import com.knf.dev.librarymanagementsystem.service.AuthorService;
import com.knf.dev.librarymanagementsystem.service.BookService;
import com.knf.dev.librarymanagementsystem.service.CategoryService;
import com.knf.dev.librarymanagementsystem.service.PublisherService;

/** FileServiceImpl con los cuatro servicios simulados y una respuesta HTTP en memoria. */
class FileServiceImplTest {

	private BookService bookService;
	private AuthorService authorService;
	private PublisherService publisherService;
	private CategoryService categoryService;
	private FileServiceImpl fileService;
	private MockHttpServletResponse response;

	@BeforeEach
	void setUp() {
		bookService = mock(BookService.class);
		authorService = mock(AuthorService.class);
		publisherService = mock(PublisherService.class);
		categoryService = mock(CategoryService.class);
		fileService = new FileServiceImpl(bookService, authorService, publisherService, categoryService);
		response = new MockHttpServletResponse();
	}

	@Nested
	@DisplayName("cabeceras de la respuesta")
	class Cabeceras {

		@ParameterizedTest(name = "{0}")
		@ValueSource(strings = {"all-book", "all-author", "all-category", "all-publisher"})
		@DisplayName("el tipo de contenido es text/csv")
		void contentType(String fileName) throws Exception {
			fileService.exportCSV(fileName, response);
			assertEquals("text/csv", response.getContentType());
		}

		@ParameterizedTest(name = "{0} -> {1}")
		@CsvSource({"all-book, Book-List.csv", "all-author, Author-List.csv", "all-category, Category-List.csv",
				"all-publisher, Publisher-List.csv", "Book-List.csv, Book-List.csv"})
		@DisplayName("se descarga como adjunto con el nombre de fichero del item")
		void contentDisposition(String fileName, String esperado) throws Exception {
			fileService.exportCSV(fileName, response);
			assertEquals("attachment; filename=\"" + esperado + "\"", response.getHeader(HttpHeaders.CONTENT_DISPOSITION));
		}
	}

	@Nested
	@DisplayName("delegación en el servicio de cada item")
	class Delegacion {

		@Test
		@DisplayName("all-book lee los libros")
		void libros() throws Exception {
			fileService.exportCSV("all-book", response);
			verify(bookService).findAllBooks();
		}

		@Test
		@DisplayName("all-author lee los autores")
		void autores() throws Exception {
			fileService.exportCSV("all-author", response);
			verify(authorService).findAllAuthors();
		}

		@Test
		@DisplayName("all-category lee las categorías")
		void categorias() throws Exception {
			fileService.exportCSV("all-category", response);
			verify(categoryService).findAllCategories();
		}

		@Test
		@DisplayName("all-publisher lee las editoriales")
		void editoriales() throws Exception {
			fileService.exportCSV("all-publisher", response);
			verify(publisherService).findAllPublishers();
		}
	}

	@Nested
	@DisplayName("contenido del CSV")
	class Contenido {

		@Test
		@DisplayName("el CSV de libros contiene el nombre del libro")
		void libro() throws Exception {
			when(bookService.findAllBooks()).thenReturn(List.of(new Book("ISBN-9", "Refactoring", "S-9", "d")));
			fileService.exportCSV("all-book", response);
			assertTrue(response.getContentAsString().contains("Refactoring"));
		}

		@Test
		@DisplayName("el CSV de autores contiene el nombre del autor")
		void autor() throws Exception {
			when(authorService.findAllAuthors()).thenReturn(List.of(new Author("Fowler", "d")));
			fileService.exportCSV("all-author", response);
			assertTrue(response.getContentAsString().contains("Fowler"));
		}

		@Test
		@DisplayName("el CSV de categorías contiene el nombre de la categoría")
		void categoria() throws Exception {
			when(categoryService.findAllCategories()).thenReturn(List.of(new Category("Software")));
			fileService.exportCSV("all-category", response);
			assertTrue(response.getContentAsString().contains("Software"));
		}

		@Test
		@DisplayName("el CSV de editoriales contiene el nombre de la editorial")
		void editorial() throws Exception {
			when(publisherService.findAllPublishers()).thenReturn(List.of(new Publisher("Pearson")));
			fileService.exportCSV("all-publisher", response);
			assertTrue(response.getContentAsString().contains("Pearson"));
		}

		@Test
		@DisplayName("frontera: sin libros el CSV queda vacío")
		void vacio() throws Exception {
			when(bookService.findAllBooks()).thenReturn(List.of());
			fileService.exportCSV("all-book", response);
			assertEquals("", response.getContentAsString());
		}
	}

	@ParameterizedTest(name = "\"{0}\"")
	@Tag("bug")
	@ValueSource(strings = {"desconocido", ""})
	@DisplayName("un nombre de exportación desconocido debe lanzar NotFoundException, no NoSuchElementException")
	void nombreDesconocido(String fileName) {
		assertThrows(NotFoundException.class, () -> fileService.exportCSV(fileName, response));
	}
}
