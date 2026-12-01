package com.knf.dev.librarymanagementsystem.controller;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.GetMapping;

/** IndexController solo publica la ruta de login. */
class IndexControllerTest {

	private final IndexController controller = new IndexController();

	@Test
	@DisplayName("login devuelve la vista login")
	void loginDevuelveLaVista() {
		assertEquals("login", controller.login());
	}

	@Test
	@DisplayName("login está asociado a GET /login")
	void loginMapeaGetLogin() throws NoSuchMethodException {
		GetMapping mapping = IndexController.class.getMethod("login").getAnnotation(GetMapping.class);
		assertArrayEquals(new String[] {"/login"}, mapping.value());
	}
}
