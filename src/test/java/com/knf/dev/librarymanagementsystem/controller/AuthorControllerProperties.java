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

import com.knf.dev.librarymanagementsystem.entity.Author;
import com.knf.dev.librarymanagementsystem.service.AuthorService;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;

/** AuthorController con páginas, tamaños e ids aleatorios. */
class AuthorControllerProperties {

  @Property(tries = 50)
  void cualquierPaginaValidaPideElIndiceAnterior(@ForAll @IntRange(min = 1, max = 1000) int page,
      @ForAll @IntRange(min = 1, max = 100) int size) {
    AuthorService service = mock(AuthorService.class);
    when(service.findPaginated(any())).thenReturn(new PageImpl<Author>(List.of()));

    new AuthorController(service).findAllAuthors(mock(Model.class), Optional.of(page), Optional.of(size));

    verify(service).findPaginated(PageRequest.of(page - 1, size));
  }

  @Property(tries = 50)
  void findAuthorByIdDelegaCualquierId(@ForAll long id) {
    AuthorService service = mock(AuthorService.class);

    new AuthorController(service).findAuthorById(id, mock(Model.class));

    verify(service).findAuthorById(id);
  }

  @Property(tries = 50)
  void deleteAuthorDelegaCualquierId(@ForAll long id) {
    AuthorService service = mock(AuthorService.class);

    new AuthorController(service).deleteAuthor(id, mock(Model.class));

    verify(service).deleteAuthor(id);
  }
}
