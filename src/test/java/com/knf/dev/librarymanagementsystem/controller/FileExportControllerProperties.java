package com.knf.dev.librarymanagementsystem.controller;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.springframework.mock.web.MockHttpServletResponse;

import com.knf.dev.librarymanagementsystem.service.FileService;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;

/** FileExportController delega cualquier nombre de fichero. */
class FileExportControllerProperties {

  @Property(tries = 100)
  void delegaCualquierNombreDeFichero(@ForAll String fileName) throws Exception {
    FileService service = mock(FileService.class);
    MockHttpServletResponse response = new MockHttpServletResponse();

    new FileExportController(service).exportCSV(fileName, response);

    verify(service).exportCSV(fileName, response);
  }
}
