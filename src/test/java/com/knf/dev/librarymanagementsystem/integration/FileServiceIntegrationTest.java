package com.knf.dev.librarymanagementsystem.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import javax.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.transaction.annotation.Transactional;

import com.knf.dev.librarymanagementsystem.entity.Author;
import com.knf.dev.librarymanagementsystem.entity.Book;
import com.knf.dev.librarymanagementsystem.entity.Category;
import com.knf.dev.librarymanagementsystem.entity.Publisher;
import com.knf.dev.librarymanagementsystem.repository.AuthorRepository;
import com.knf.dev.librarymanagementsystem.repository.BookRepository;
import com.knf.dev.librarymanagementsystem.repository.CategoryRepository;
import com.knf.dev.librarymanagementsystem.repository.PublisherRepository;
import com.knf.dev.librarymanagementsystem.service.FileService;

/**
 * Integración FileService + BookService/AuthorService/CategoryService/PublisherService + Mapper
 * + repositorios (H2). La exportación CSV lee de la base de datos real.
 */
@SpringBootTest
@Transactional
class FileServiceIntegrationTest {

	@Autowired
	private FileService fileService;

	@Autowired
	private BookRepository bookRepository;

	@Autowired
	private AuthorRepository authorRepository;

	@Autowired
	private CategoryRepository categoryRepository;

	@Autowired
	private PublisherRepository publisherRepository;

	@Autowired
	private EntityManager entityManager;

	@BeforeEach
	void catalogoVacio() {
		bookRepository.deleteAll();
		authorRepository.deleteAll();
		categoryRepository.deleteAll();
		publisherRepository.deleteAll();
		entityManager.flush();
	}

	private void guardarLibroCompleto(String isbn, String nombre) {
		Book book = new Book(isbn, nombre, "SER-" + isbn, "descripcion");
		book.addAuthors(new Author("Autor " + nombre, "d"));
		book.addCategories(new Category("Categoria " + nombre));
		book.addPublishers(new Publisher("Editorial " + nombre));
		bookRepository.save(book);
		entityManager.flush();
		entityManager.clear();
	}

	private String exportar(String fileName) throws Exception {
		MockHttpServletResponse response = new MockHttpServletResponse();
		fileService.exportCSV(fileName, response);
		return response.getContentAsString();
	}

	private static long lineas(String csv) {
		return csv.lines().filter(l -> !l.isBlank()).count();
	}

	@ParameterizedTest(name = "{0}")
	@ValueSource(strings = {"all-book", "all-author", "all-category", "all-publisher"})
	@DisplayName("frontera: con la base de datos vacía el CSV no tiene filas")
	void vacio(String fileName) throws Exception {
		assertEquals("", exportar(fileName));
	}

	@Test
	@DisplayName("el CSV de libros contiene el libro guardado")
	void libroGuardado() throws Exception {
		guardarLibroCompleto("FS-1", "Refactoring");
		assertTrue(exportar("all-book").contains("Refactoring"));
	}

	@Test
	@DisplayName("el CSV de autores contiene el autor guardado con el libro")
	void autorGuardado() throws Exception {
		guardarLibroCompleto("FS-1", "Refactoring");
		assertTrue(exportar("all-author").contains("Autor Refactoring"));
	}

	@Test
	@DisplayName("el CSV de categorías contiene la categoría guardada con el libro")
	void categoriaGuardada() throws Exception {
		guardarLibroCompleto("FS-1", "Refactoring");
		assertTrue(exportar("all-category").contains("Categoria Refactoring"));
	}

	@Test
	@DisplayName("el CSV de editoriales contiene la editorial guardada con el libro")
	void editorialGuardada() throws Exception {
		guardarLibroCompleto("FS-1", "Refactoring");
		assertTrue(exportar("all-publisher").contains("Editorial Refactoring"));
	}

	@Test
	@DisplayName("tres libros guardados dan la cabecera más tres filas en el CSV de libros")
	void tresLibrosTresFilas() throws Exception {
		guardarLibroCompleto("FS-1", "Uno");
		guardarLibroCompleto("FS-2", "Dos");
		guardarLibroCompleto("FS-3", "Tres");
		assertEquals(1 + 3, lineas(exportar("all-book")));
	}

	@Test
	@DisplayName("exportar por nombre de fichero da el mismo CSV que por nombre de item")
	void porNombreDeFichero() throws Exception {
		guardarLibroCompleto("FS-1", "Refactoring");
		assertEquals(exportar("all-book"), exportar("Book-List.csv"));
	}
}
