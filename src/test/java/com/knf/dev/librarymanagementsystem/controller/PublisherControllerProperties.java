package com.knf.dev.librarymanagementsystem.controller;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.springframework.ui.Model;

import com.knf.dev.librarymanagementsystem.service.PublisherService;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;

/** PublisherController con ids aleatorios. */
class PublisherControllerProperties {

  @Property(tries = 50)
  void findPublisherByIdDelegaCualquierId(@ForAll long id) {
    PublisherService service = mock(PublisherService.class);

    new PublisherController(service).findPublisherById(id, mock(Model.class));

    verify(service).findPublisherById(id);
  }

  @Property(tries = 50)
  void showUpdateFormDelegaCualquierId(@ForAll long id) {
    PublisherService service = mock(PublisherService.class);

    new PublisherController(service).showUpdateForm(id, mock(Model.class));

    verify(service).findPublisherById(id);
  }

  @Property(tries = 50)
  void deletePublisherDelegaCualquierId(@ForAll long id) {
    PublisherService service = mock(PublisherService.class);

    new PublisherController(service).deletePublisher(id, mock(Model.class));

    verify(service).deletePublisher(id);
  }
}
