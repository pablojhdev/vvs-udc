package com.knf.dev.librarymanagementsystem.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import com.knf.dev.librarymanagementsystem.entity.Publisher;
import com.knf.dev.librarymanagementsystem.service.PublisherService;

/**
 * PublisherController con el servicio simulado. Se comprueba la delegación, el modelo y las
 * redirecciones; no que las vistas existan (frontend fuera de alcance).
 */
class PublisherControllerTest {

	private PublisherService publisherService;
	private PublisherController controller;
	private Model model;

	@BeforeEach
	void setUp() {
		publisherService = mock(PublisherService.class);
		controller = new PublisherController(publisherService);
		model = mock(Model.class);
	}

	private BindingResult resultado(boolean errores) {
		BindingResult result = mock(BindingResult.class);
		when(result.hasErrors()).thenReturn(errores);
		return result;
	}

	@Nested
	@DisplayName("findAllPublishers")
	class FindAll {

		@Test
		@DisplayName("delega en findAllPublishers")
		void delega() {
			controller.findAllPublishers(model);
			verify(publisherService).findAllPublishers();
		}

		@Test
		@DisplayName("añade las editoriales al modelo")
		void modelo() {
			List<Publisher> editoriales = List.of(new Publisher("P1"), new Publisher("P2"));
			when(publisherService.findAllPublishers()).thenReturn(editoriales);
			controller.findAllPublishers(model);
			verify(model).addAttribute("publishers", editoriales);
		}

		@Test
		@DisplayName("frontera: sin editoriales añade una lista vacía")
		void vacio() {
			when(publisherService.findAllPublishers()).thenReturn(List.of());
			controller.findAllPublishers(model);
			verify(model).addAttribute("publishers", List.of());
		}

		@Test
		@DisplayName("devuelve list-publishers")
		void vista() {
			assertEquals("list-publishers", controller.findAllPublishers(model));
		}
	}

	@Nested
	@DisplayName("findPublisherById")
	class FindById {

		@Test
		@DisplayName("delega en findPublisherById")
		void delega() {
			when(publisherService.findPublisherById(5L)).thenReturn(new Publisher("P"));
			controller.findPublisherById(5L, model);
			verify(publisherService).findPublisherById(5L);
		}

		@Test
		@DisplayName("añade la editorial encontrada al modelo")
		void modelo() {
			Publisher publisher = new Publisher("P");
			when(publisherService.findPublisherById(5L)).thenReturn(publisher);
			controller.findPublisherById(5L, model);
			verify(model).addAttribute("publisher", publisher);
		}

		@Test
		@DisplayName("devuelve un nombre de vista (la plantilla es frontend, fuera de alcance)")
		void devuelveVista() {
			when(publisherService.findPublisherById(5L)).thenReturn(new Publisher("P"));
			assertFalse(controller.findPublisherById(5L, model).isBlank());
		}
	}

	@Nested
	@DisplayName("showCreateForm")
	class ShowCreate {

		@Test
		@DisplayName("devuelve add-publisher")
		void vista() {
			assertEquals("add-publisher", controller.showCreateForm(new Publisher()));
		}

		@Test
		@DisplayName("no consulta el servicio")
		void noConsulta() {
			controller.showCreateForm(new Publisher());
			verify(publisherService, never()).findAllPublishers();
		}
	}

	@Nested
	@DisplayName("createPublisher")
	class Create {

		@Test
		@DisplayName("sin errores redirige a /publishers")
		void ok() {
			assertEquals("redirect:/publishers", controller.createPublisher(new Publisher("P"), resultado(false), model));
		}

		@Test
		@DisplayName("sin errores delega en createPublisher")
		void delega() {
			Publisher publisher = new Publisher("P");
			controller.createPublisher(publisher, resultado(false), model);
			verify(publisherService).createPublisher(publisher);
		}

		@Test
		@DisplayName("con errores no guarda")
		void conErroresNoGuarda() {
			controller.createPublisher(new Publisher("P"), resultado(true), model);
			verify(publisherService, never()).createPublisher(any());
		}

		@Test
		@DisplayName("con errores vuelve a add-publisher")
		void conErrores() {
			assertEquals("add-publisher", controller.createPublisher(new Publisher("P"), resultado(true), model));
		}
	}

	@Nested
	@DisplayName("showUpdateForm")
	class ShowUpdate {

		@Test
		@DisplayName("devuelve update-publisher")
		void vista() {
			when(publisherService.findPublisherById(1L)).thenReturn(new Publisher("P"));
			assertEquals("update-publisher", controller.showUpdateForm(1L, model));
		}

		@Test
		@DisplayName("añade la editorial a editar al modelo")
		void modelo() {
			Publisher publisher = new Publisher("P");
			when(publisherService.findPublisherById(1L)).thenReturn(publisher);
			controller.showUpdateForm(1L, model);
			verify(model).addAttribute("publisher", publisher);
		}
	}

	@Nested
	@DisplayName("updatePublisher")
	class Update {

		@Test
		@DisplayName("sin errores redirige a /publishers")
		void ok() {
			assertEquals("redirect:/publishers", controller.updatePublisher(1L, new Publisher("P"), resultado(false), model));
		}

		@Test
		@DisplayName("sin errores delega en updatePublisher")
		void delega() {
			Publisher publisher = new Publisher("P");
			controller.updatePublisher(1L, publisher, resultado(false), model);
			verify(publisherService).updatePublisher(publisher);
		}

		@Test
		@DisplayName("con errores fija el id de la ruta en la editorial")
		void conErroresFijaId() {
			Publisher publisher = new Publisher("P");
			controller.updatePublisher(4L, publisher, resultado(true), model);
			assertEquals(4L, publisher.getId());
		}

		@Test
		@DisplayName("con errores no actualiza")
		void conErroresNoActualiza() {
			controller.updatePublisher(4L, new Publisher("P"), resultado(true), model);
			verify(publisherService, never()).updatePublisher(any());
		}

		@Test
		@DisplayName("con errores devuelve un nombre de vista (la plantilla es frontend, fuera de alcance)")
		void conErroresDevuelveVista() {
			assertFalse(controller.updatePublisher(4L, new Publisher("P"), resultado(true), model).isBlank());
		}
	}

	@Nested
	@DisplayName("deletePublisher")
	class Delete {

		@Test
		@DisplayName("redirige a /publishers")
		void redirige() {
			assertEquals("redirect:/publishers", controller.deletePublisher(1L, model));
		}

		@Test
		@DisplayName("delega en deletePublisher con el id de la ruta")
		void delega() {
			controller.deletePublisher(2L, model);
			verify(publisherService).deletePublisher(2L);
		}
	}
}
