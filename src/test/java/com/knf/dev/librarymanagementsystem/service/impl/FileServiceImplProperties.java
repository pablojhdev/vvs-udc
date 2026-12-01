package com.knf.dev.librarymanagementsystem.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.springframework.mock.web.MockHttpServletResponse;

import com.knf.dev.librarymanagementsystem.entity.Book;
import com.knf.dev.librarymanagementsystem.entity.Category;
import com.knf.dev.librarymanagementsystem.service.AuthorService;
import com.knf.dev.librarymanagementsystem.service.BookService;
import com.knf.dev.librarymanagementsystem.service.CategoryService;
import com.knf.dev.librarymanagementsystem.service.PublisherService;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.AlphaChars;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.StringLength;

/** FileServiceImpl con catálogos y nombres aleatorios (servicios simulados). */
class FileServiceImplProperties {

  private final BookService bookService = mock(BookService.class);
  private final CategoryService categoryService = mock(CategoryService.class);
  private final FileServiceImpl fileService = new FileServiceImpl(bookService, mock(AuthorService.class),
      mock(PublisherService.class), categoryService);

  @Property(tries = 30)
  void elCsvDeLibrosContieneCualquierNombre(@ForAll @AlphaChars @StringLength(min = 1, max = 30) String name)
      throws Exception {
    when(bookService.findAllBooks()).thenReturn(List.of(new Book("ISBN", name, "S", "d")));
    MockHttpServletResponse response = new MockHttpServletResponse();

    fileService.exportCSV("all-book", response);

    assertTrue(response.getContentAsString().contains(name));
  }

  @Property(tries = 30)
  void nCategoriasDanCabeceraMasNFilas(@ForAll @IntRange(min = 1, max = 25) int n) throws Exception {
    List<Category> categorias = new ArrayList<>();
    for (int i = 0; i < n; i++) {
      categorias.add(new Category("Categoria" + i));
    }
    when(categoryService.findAllCategories()).thenReturn(categorias);
    MockHttpServletResponse response = new MockHttpServletResponse();

    fileService.exportCSV("all-category", response);

    assertEquals(1 + n, response.getContentAsString().lines().filter(l -> !l.isBlank()).count());
  }
}
