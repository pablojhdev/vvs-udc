package com.knf.dev.librarymanagementsystem.quality;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.knf.dev.librarymanagementsystem.entity.Category;
import com.knf.dev.librarymanagementsystem.repository.CategoryRepository;
import com.knf.dev.librarymanagementsystem.service.impl.CategoryServiceImpl;
import com.knf.dev.librarymanagementsystem.support.JetmSupport;

import etm.core.monitor.EtmMonitor;
import etm.core.monitor.EtmPoint;
import etm.core.renderer.SimpleTextRenderer;

class CategoryServiceImplPerformanceTest {

	@Test
	@DisplayName("findAllCategories de 5000 categorías en memoria queda por debajo del techo")
	void mideFindAllConListaGrande() {
		EtmMonitor monitor = JetmSupport.monitor();
		CategoryRepository repository = mock(CategoryRepository.class);
		CategoryServiceImpl service = new CategoryServiceImpl(repository);
		when(repository.findAll()).thenReturn(categorias(5000));

		for (int i = 0; i < 20; i++) {
			EtmPoint point = monitor.createPoint("category.findAll.n=5000");
			try {
				service.findAllCategories();
			} finally {
				point.collect();
			}
		}

		StringWriter buffer = new StringWriter();
		monitor.render(new SimpleTextRenderer(buffer));
		System.out.println(buffer);

		JetmSupport.assertAverageBelow(monitor, "category.findAll.n=5000", JetmSupport.UNIDAD_MAX_MS);
	}

	private List<Category> categorias(int n) {
		List<Category> categories = new ArrayList<>(n);
		for (int i = 0; i < n; i++) {
			Category category = new Category("category-" + i);
			category.setId((long) i);
			categories.add(category);
		}
		return categories;
	}
}
