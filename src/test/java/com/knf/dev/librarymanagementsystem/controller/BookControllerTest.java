package com.knf.dev.librarymanagementsystem.controller;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import com.knf.dev.librarymanagementsystem.entity.Author;
import com.knf.dev.librarymanagementsystem.entity.Book;
import com.knf.dev.librarymanagementsystem.entity.Category;
import com.knf.dev.librarymanagementsystem.entity.Publisher;
import com.knf.dev.librarymanagementsystem.service.AuthorService;
import com.knf.dev.librarymanagementsystem.service.BookService;
import com.knf.dev.librarymanagementsystem.service.CategoryService;
import com.knf.dev.librarymanagementsystem.service.PublisherService;

/**
 * BookController con los cuatro servicios simulados. Se comprueba la delegación, el modelo y
 * las redirecciones; no que las vistas existan (frontend fuera de alcance).
 */
class BookControllerTest {

	private BookService bookService;
	private AuthorService authorService;
	private CategoryService categoryService;
	private PublisherService publisherService;
	private BookController controller;
	private Model model;

	@BeforeEach
	void setUp() {
		bookService = mock(BookService.class);
		authorService = mock(AuthorService.class);
		categoryService = mock(CategoryService.class);
		publisherService = mock(PublisherService.class);
		controller = new BookController(publisherService, categoryService, bookService, authorService);
		model = mock(Model.class);
	}

	private static Book libro() {
		return new Book("ISBN-1", "Libro", "S-1", "descripcion");
	}

	private static Page<Book> pagina(int total, Pageable pageable) {
		List<Book> contenido = Collections.nCopies(Math.min(total, pageable.getPageSize()), libro());
		return new PageImpl<>(contenido, pageable, total);
	}

	private BindingResult resultado(boolean errores) {
		BindingResult result = mock(BindingResult.class);
		when(result.hasErrors()).thenReturn(errores);
		return result;
	}

	@Nested
	@DisplayName("findAllBooks (paginación)")
	class FindAll {

		@Test
		@DisplayName("sin parámetros pide la primera página de 5")
		void paginaPorDefecto() {
			when(bookService.findPaginated(any())).thenReturn(pagina(0, PageRequest.of(0, 5)));
			controller.findAllBooks(model, Optional.empty(), Optional.empty());
			verify(bookService).findPaginated(PageRequest.of(0, 5));
		}

		@Test
		@DisplayName("page=2 y size=3 piden el índice 1 con tamaño 3")
		void paginaPedida() {
			when(bookService.findPaginated(any())).thenReturn(pagina(0, PageRequest.of(1, 3)));
			controller.findAllBooks(model, Optional.of(2), Optional.of(3));
			verify(bookService).findPaginated(PageRequest.of(1, 3));
		}

		@Test
		@DisplayName("frontera: 5 libros en páginas de 5 dan un único número de página")
		void unaPagina() {
			when(bookService.findPaginated(any())).thenReturn(pagina(5, PageRequest.of(0, 5)));
			controller.findAllBooks(model, Optional.empty(), Optional.empty());
			verify(model).addAttribute("pageNumbers", List.of(1));
		}

		@Test
		@DisplayName("frontera: 6 libros en páginas de 5 dan dos números de página")
		void dosPaginas() {
			when(bookService.findPaginated(any())).thenReturn(pagina(6, PageRequest.of(0, 5)));
			controller.findAllBooks(model, Optional.empty(), Optional.empty());
			verify(model).addAttribute("pageNumbers", List.of(1, 2));
		}

		@Test
		@DisplayName("frontera: sin libros no añade números de página")
		void sinLibros() {
			when(bookService.findPaginated(any())).thenReturn(pagina(0, PageRequest.of(0, 5)));
			controller.findAllBooks(model, Optional.empty(), Optional.empty());
			verify(model, never()).addAttribute(eq("pageNumbers"), any());
		}

		@Test
		@DisplayName("devuelve list-books")
		void vista() {
			when(bookService.findPaginated(any())).thenReturn(pagina(0, PageRequest.of(0, 5)));
			assertEquals("list-books", controller.findAllBooks(model, Optional.empty(), Optional.empty()));
		}

		@Test
		@Tag("bug")
		@DisplayName("frontera: page=0 no debe provocar un error (PageRequest con índice -1)")
		void paginaCeroNoFalla() {
			when(bookService.findPaginated(any())).thenReturn(pagina(0, PageRequest.of(0, 5)));
			assertDoesNotThrow(() -> controller.findAllBooks(model, Optional.of(0), Optional.empty()));
		}

		@Test
		@Tag("bug")
		@DisplayName("frontera: size=0 no debe provocar un error (PageRequest de tamaño 0)")
		void tamanoCeroNoFalla() {
			when(bookService.findPaginated(any())).thenReturn(pagina(0, PageRequest.of(0, 5)));
			assertDoesNotThrow(() -> controller.findAllBooks(model, Optional.empty(), Optional.of(0)));
		}
	}

	@Nested
	@DisplayName("searchBook")
	class Search {

		@ParameterizedTest(name = "keyword=\"{0}\"")
		@NullSource
		@ValueSource(strings = {"", "Spring", "ISBN-1"})
		@DisplayName("delega la palabra clave en searchBooks")
		void delega(String keyword) {
			controller.searchBook(keyword, model);
			verify(bookService).searchBooks(keyword);
		}

		@Test
		@DisplayName("añade el resultado de la búsqueda al modelo")
		void modelo() {
			List<Book> encontrados = List.of(libro());
			when(bookService.searchBooks("Spring")).thenReturn(encontrados);
			controller.searchBook("Spring", model);
			verify(model).addAttribute("books", encontrados);
		}

		@Test
		@DisplayName("conserva la palabra clave en el modelo")
		void keywordEnElModelo() {
			controller.searchBook("Spring", model);
			verify(model).addAttribute("keyword", "Spring");
		}

		@Test
		@DisplayName("devuelve list-books")
		void vista() {
			assertEquals("list-books", controller.searchBook("Spring", model));
		}
	}

	@Nested
	@DisplayName("findBookById")
	class FindById {

		@Test
		@DisplayName("delega en findBookById")
		void delega() {
			when(bookService.findBookById(4L)).thenReturn(libro());
			controller.findBookById(4L, model);
			verify(bookService).findBookById(4L);
		}

		@Test
		@DisplayName("añade el libro al modelo")
		void modelo() {
			Book book = libro();
			when(bookService.findBookById(4L)).thenReturn(book);
			controller.findBookById(4L, model);
			verify(model).addAttribute("book", book);
		}

		@Test
		@DisplayName("devuelve list-book")
		void vista() {
			when(bookService.findBookById(4L)).thenReturn(libro());
			assertEquals("list-book", controller.findBookById(4L, model));
		}
	}

	@Nested
	@DisplayName("showCreateForm")
	class ShowCreate {

		@Test
		@DisplayName("añade las categorías al modelo")
		void categorias() {
			List<Category> categorias = List.of(new Category("C"));
			when(categoryService.findAllCategories()).thenReturn(categorias);
			controller.showCreateForm(libro(), model);
			verify(model).addAttribute("categories", categorias);
		}

		@Test
		@DisplayName("añade los autores al modelo")
		void autores() {
			List<Author> autores = List.of(new Author("A", "d"));
			when(authorService.findAllAuthors()).thenReturn(autores);
			controller.showCreateForm(libro(), model);
			verify(model).addAttribute("authors", autores);
		}

		@Test
		@DisplayName("añade las editoriales al modelo")
		void editoriales() {
			List<Publisher> editoriales = List.of(new Publisher("P"));
			when(publisherService.findAllPublishers()).thenReturn(editoriales);
			controller.showCreateForm(libro(), model);
			verify(model).addAttribute("publishers", editoriales);
		}

		@Test
		@DisplayName("devuelve add-book")
		void vista() {
			assertEquals("add-book", controller.showCreateForm(libro(), model));
		}
	}

	@Nested
	@DisplayName("createBook")
	class Create {

		@Test
		@DisplayName("sin errores redirige a /books")
		void ok() {
			assertEquals("redirect:/books", controller.createBook(libro(), resultado(false), model));
		}

		@Test
		@DisplayName("sin errores delega en createBook")
		void delega() {
			Book book = libro();
			controller.createBook(book, resultado(false), model);
			verify(bookService).createBook(book);
		}

		@Test
		@DisplayName("con errores no guarda")
		void conErroresNoGuarda() {
			controller.createBook(libro(), resultado(true), model);
			verify(bookService, never()).createBook(any());
		}

		@Test
		@DisplayName("con errores vuelve a add-book")
		void conErrores() {
			assertEquals("add-book", controller.createBook(libro(), resultado(true), model));
		}
	}

	@Nested
	@DisplayName("showUpdateForm")
	class ShowUpdate {

		@Test
		@DisplayName("delega en findBookById")
		void delega() {
			when(bookService.findBookById(2L)).thenReturn(libro());
			controller.showUpdateForm(2L, model);
			verify(bookService).findBookById(2L);
		}

		@Test
		@DisplayName("añade el libro a editar al modelo")
		void modelo() {
			Book book = libro();
			when(bookService.findBookById(2L)).thenReturn(book);
			controller.showUpdateForm(2L, model);
			verify(model).addAttribute("book", book);
		}

		@Test
		@DisplayName("devuelve update-book")
		void vista() {
			when(bookService.findBookById(2L)).thenReturn(libro());
			assertEquals("update-book", controller.showUpdateForm(2L, model));
		}
	}

	@Nested
	@DisplayName("updateBook")
	class Update {

		@Test
		@DisplayName("sin errores redirige a /books")
		void ok() {
			assertEquals("redirect:/books", controller.updateBook(1L, libro(), resultado(false), model));
		}

		@Test
		@DisplayName("sin errores delega en updateBook")
		void delega() {
			Book book = libro();
			controller.updateBook(1L, book, resultado(false), model);
			verify(bookService).updateBook(book);
		}

		@Test
		@DisplayName("con errores fija el id de la ruta en el libro")
		void conErroresFijaId() {
			Book book = libro();
			controller.updateBook(8L, book, resultado(true), model);
			assertEquals(8L, book.getId());
		}

		@Test
		@DisplayName("con errores no actualiza")
		void conErroresNoActualiza() {
			controller.updateBook(8L, libro(), resultado(true), model);
			verify(bookService, never()).updateBook(any());
		}

		@Test
		@DisplayName("con errores vuelve a update-book")
		void conErrores() {
			assertEquals("update-book", controller.updateBook(8L, libro(), resultado(true), model));
		}
	}

	@Nested
	@DisplayName("deleteBook")
	class Delete {

		@Test
		@DisplayName("redirige a /books")
		void redirige() {
			assertEquals("redirect:/books", controller.deleteBook(1L, model));
		}

		@Test
		@DisplayName("delega en deleteBook con el id de la ruta")
		void delega() {
			controller.deleteBook(6L, model);
			verify(bookService).deleteBook(6L);
		}
	}
}
