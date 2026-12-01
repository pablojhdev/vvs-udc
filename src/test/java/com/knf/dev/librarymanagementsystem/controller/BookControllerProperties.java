package com.knf.dev.librarymanagementsystem.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.ui.Model;

import com.knf.dev.librarymanagementsystem.entity.Book;
import com.knf.dev.librarymanagementsystem.service.AuthorService;
import com.knf.dev.librarymanagementsystem.service.BookService;
import com.knf.dev.librarymanagementsystem.service.CategoryService;
import com.knf.dev.librarymanagementsystem.service.PublisherService;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;

/** BookController con páginas, tamaños, palabras clave e ids aleatorios. */
class BookControllerProperties {

  private static BookController controlador(BookService bookService) {
    return new BookController(mock(PublisherService.class), mock(CategoryService.class), bookService,
        mock(AuthorService.class));
  }

  @Property(tries = 50)
  void cualquierPaginaValidaPideElIndiceAnterior(@ForAll @IntRange(min = 1, max = 1000) int page,
      @ForAll @IntRange(min = 1, max = 100) int size) {
    BookService service = mock(BookService.class);
    when(service.findPaginated(any())).thenReturn(new PageImpl<Book>(List.of()));

    controlador(service).findAllBooks(mock(Model.class), Optional.of(page), Optional.of(size));

    verify(service).findPaginated(PageRequest.of(page - 1, size));
  }

  @Property(tries = 50)
  void searchBookDelegaCualquierPalabraClave(@ForAll String keyword) {
    BookService service = mock(BookService.class);

    controlador(service).searchBook(keyword, mock(Model.class));

    verify(service).searchBooks(keyword);
  }

  @Property(tries = 50)
  void deleteBookDelegaCualquierId(@ForAll long id) {
    BookService service = mock(BookService.class);

    controlador(service).deleteBook(id, mock(Model.class));

    verify(service).deleteBook(id);
  }
}
