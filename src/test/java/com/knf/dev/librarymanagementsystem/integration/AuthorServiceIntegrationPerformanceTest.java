package com.knf.dev.librarymanagementsystem.integration;

import com.knf.dev.librarymanagementsystem.entity.Author;
import com.knf.dev.librarymanagementsystem.repository.AuthorRepository;
import com.knf.dev.librarymanagementsystem.repository.BookRepository;
import com.knf.dev.librarymanagementsystem.service.AuthorService;
import com.knf.dev.librarymanagementsystem.support.JetmSupport;
import etm.core.monitor.EtmMonitor;
import etm.core.monitor.EtmPoint;
import etm.core.renderer.SimpleTextRenderer;
import java.io.StringWriter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

/**
 * Rendimiento de findPaginated contra H2. La prueba de unidad mide el mismo método con un mock;
 * aquí el tiempo incluye la lectura real de la tabla.
 */
@SpringBootTest
@Transactional
class AuthorServiceIntegrationPerformanceTest {

  private static final String PUNTO = "integration.findPaginated.n=25";

  @Autowired private AuthorService authorService;
  @Autowired private AuthorRepository authorRepository;
  @Autowired private BookRepository bookRepository;

  @BeforeEach
  void catalogoVacio() {
    bookRepository.deleteAll();
    authorRepository.deleteAll();
  }

  @Test
  @DisplayName("findPaginated de 25 autores en H2 queda por debajo del techo")
  void mideFindPaginatedContraH2() {
    for (int i = 0; i < 25; i++) {
      authorService.createAuthor(new Author("Rend-" + i, "d"));
    }
    EtmMonitor monitor = JetmSupport.monitor();
    for (int i = 0; i < 10; i++) {
      EtmPoint point = monitor.createPoint(PUNTO);
      try {
        authorService.findPaginated(PageRequest.of(0, 10));
      } finally {
        point.collect();
      }
    }
    StringWriter buffer = new StringWriter();
    monitor.render(new SimpleTextRenderer(buffer));
    System.out.println(buffer);

    JetmSupport.assertAverageBelow(monitor, PUNTO, JetmSupport.INTEGRACION_MAX_MS);
  }
}
