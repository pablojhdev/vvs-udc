package com.knf.dev.librarymanagementsystem.quality;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.knf.dev.librarymanagementsystem.entity.Publisher;
import com.knf.dev.librarymanagementsystem.repository.PublisherRepository;
import com.knf.dev.librarymanagementsystem.service.impl.PublisherServiceImpl;
import com.knf.dev.librarymanagementsystem.support.JetmSupport;
import com.knf.dev.librarymanagementsystem.util.Mapper;

import etm.core.monitor.EtmMonitor;
import etm.core.monitor.EtmPoint;
import etm.core.renderer.SimpleTextRenderer;

class PublisherServiceImplPerformanceTest {

  @Test
  void testMeasureFindAllPublishersAndMapperWithGrowingLists() {
    EtmMonitor monitor = JetmSupport.monitor();
    measure(monitor, "publisher.findAllYMapper.n=100", 100, 50);
    measure(monitor, "publisher.findAllYMapper.n=5000", 5000, 20);

    StringWriter buffer = new StringWriter();
    monitor.render(new SimpleTextRenderer(buffer));
    System.out.println(buffer);

    JetmSupport.assertAverageBelow(monitor, "publisher.findAllYMapper.n=5000", JetmSupport.UNIDAD_MAX_MS);
  }

  private void measure(EtmMonitor monitor, String pointName, int publishers, int repetitions) {
    PublisherRepository repository = mock(PublisherRepository.class);
    PublisherServiceImpl service = new PublisherServiceImpl(repository);
    when(repository.findAll()).thenReturn(listOfPublishers(publishers));

    for (int i = 0; i < repetitions; i++) {
      EtmPoint point = monitor.createPoint(pointName);
      try {
        Mapper.publisherModelToVo(service.findAllPublishers());
      } finally {
        point.collect();
      }
    }
  }

  private List<Publisher> listOfPublishers(int n) {
    List<Publisher> publishers = new ArrayList<>(n);
    for (int i = 0; i < n; i++) {
      Publisher publisher = new Publisher("publisher-" + i);
      publisher.setId((long) i);
      publishers.add(publisher);
    }
    return publishers;
  }
}