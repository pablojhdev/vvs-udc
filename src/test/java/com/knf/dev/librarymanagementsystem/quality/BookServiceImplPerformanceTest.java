package com.knf.dev.librarymanagementsystem.quality;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.knf.dev.librarymanagementsystem.entity.Book;
import com.knf.dev.librarymanagementsystem.repository.BookRepository;
import com.knf.dev.librarymanagementsystem.service.impl.BookServiceImpl;
import com.knf.dev.librarymanagementsystem.support.JetmSupport;
import etm.core.monitor.EtmMonitor;
import etm.core.monitor.EtmPoint;
import etm.core.renderer.SimpleTextRenderer;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;

/**
 * Rendimiento de {@link BookServiceImpl#findPaginated} con JETM. La paginación lee todo
 * findAll en memoria; se mide con listas de 100 y 5000 libros.
 */
class BookServiceImplPerformanceTest {

  @Test
  @DisplayName("findPaginated de 5000 libros en memoria queda por debajo del techo")
  void medirFindPaginatedConListasCrecientes() {
    EtmMonitor monitor = JetmSupport.monitor();
    medir(monitor, "findPaginated.n=100", 100, 50);
    medir(monitor, "findPaginated.n=5000", 5000, 20);

    StringWriter buffer = new StringWriter();
    monitor.render(new SimpleTextRenderer(buffer));
    System.out.println(buffer);

    JetmSupport.assertAverageBelow(monitor, "findPaginated.n=5000", JetmSupport.UNIDAD_MAX_MS);
  }

  private void medir(EtmMonitor monitor, String pointName, int books, int repetitions) {
    BookRepository repository = mock(BookRepository.class);
    BookServiceImpl service = new BookServiceImpl(repository);
    when(repository.findAll()).thenReturn(listaDeLibros(books));

    for (int i = 0; i < repetitions; i++) {
      EtmPoint point = monitor.createPoint(pointName);
      try {
        service.findPaginated(PageRequest.of(0, 20));
      } finally {
        point.collect();
      }
    }
  }

  private List<Book> listaDeLibros(int n) {
    List<Book> books = new ArrayList<>(n);
    for (int i = 0; i < n; i++) {
      Book book = new Book("ISBN-" + i, "Libro " + i, "S" + i, "descripcion");
      book.setId((long) i);
      books.add(book);
    }
    return books;
  }
}
