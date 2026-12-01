package com.knf.dev.librarymanagementsystem.controller;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.io.IOException;

import javax.servlet.http.HttpServletResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;

import com.knf.dev.librarymanagementsystem.service.FileService;

/** FileExportController delega la exportación en FileService. */
class FileExportControllerTest {

	private FileService fileService;
	private FileExportController controller;
	private HttpServletResponse response;

	@BeforeEach
	void setUp() {
		fileService = mock(FileService.class);
		controller = new FileExportController(fileService);
		response = new MockHttpServletResponse();
	}

	@ParameterizedTest(name = "fileName=\"{0}\"")
	@ValueSource(strings = {"all-book", "all-author", "Category-List.csv", "desconocido", ""})
	@DisplayName("delega el nombre recibido y la respuesta en exportCSV")
	void delega(String fileName) throws Exception {
		controller.exportCSV(fileName, response);
		verify(fileService).exportCSV(fileName, response);
	}

	@Test
	@DisplayName("propaga la excepción del servicio sin envolverla")
	void propagaExcepcion() throws Exception {
		IOException error = new IOException("fallo de escritura");
		doThrow(error).when(fileService).exportCSV("all-book", response);
		assertSame(error, assertThrows(IOException.class, () -> controller.exportCSV("all-book", response)));
	}
}
