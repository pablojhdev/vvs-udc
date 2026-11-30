package com.knf.dev.librarymanagementsystem.integration;

import java.io.StringWriter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.knf.dev.librarymanagementsystem.entity.Category;
import com.knf.dev.librarymanagementsystem.repository.BookRepository;
import com.knf.dev.librarymanagementsystem.repository.CategoryRepository;
import com.knf.dev.librarymanagementsystem.service.CategoryService;
import com.knf.dev.librarymanagementsystem.support.JetmSupport;

import etm.core.monitor.EtmMonitor;
import etm.core.monitor.EtmPoint;
import etm.core.renderer.SimpleTextRenderer;

@SpringBootTest
@Transactional
class CategoryServiceIntegrationPerformanceTest {

	private static final String PUNTO = "integration.findAllCategories.n=25";

	@Autowired
	private CategoryService categoryService;

	@Autowired
	private CategoryRepository categoryRepository;

	@Autowired
	private BookRepository bookRepository;

	@BeforeEach
	void catalogoVacio() {
		bookRepository.deleteAll();
		categoryRepository.deleteAll();
	}

	@Test
	@DisplayName("findAllCategories de 25 categorías en H2 queda por debajo del techo")
	void mideFindAllContraH2() {
		for (int i = 0; i < 25; i++) {
			categoryService.createCategory(new Category("Rend-" + i));
		}
		EtmMonitor monitor = JetmSupport.monitor();
		for (int i = 0; i < 10; i++) {
			EtmPoint point = monitor.createPoint(PUNTO);
			try {
				categoryService.findAllCategories();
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
