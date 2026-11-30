package com.knf.dev.librarymanagementsystem.integration;

import java.io.StringWriter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.knf.dev.librarymanagementsystem.entity.Publisher;
import com.knf.dev.librarymanagementsystem.repository.BookRepository;
import com.knf.dev.librarymanagementsystem.repository.PublisherRepository;
import com.knf.dev.librarymanagementsystem.service.PublisherService;
import com.knf.dev.librarymanagementsystem.support.JetmSupport;

import etm.core.monitor.EtmMonitor;
import etm.core.monitor.EtmPoint;
import etm.core.renderer.SimpleTextRenderer;

@SpringBootTest
@Transactional
class PublisherServiceIntegrationPerformanceTest {

  private static final String PUNTO = "integration.findAllPublishers.n=25";

  @Autowired
  private PublisherService publisherService;

  @Autowired
  private PublisherRepository publisherRepository;

  @Autowired
  private BookRepository bookRepository;

  @BeforeEach
  void catalogoVacio() {
    bookRepository.deleteAll();
    publisherRepository.deleteAll();
  }

  @Test
  void testMeasureFindAllPublishersAgainstH2() {
    for (int i = 0; i < 25; i++) {
      publisherService.createPublisher(new Publisher("Rend-" + i));
    }
    EtmMonitor monitor = JetmSupport.monitor();
    for (int i = 0; i < 10; i++) {
      EtmPoint point = monitor.createPoint(PUNTO);
      try {
        publisherService.findAllPublishers();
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