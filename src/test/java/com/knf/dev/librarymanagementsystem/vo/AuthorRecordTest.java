package com.knf.dev.librarymanagementsystem.vo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** AuthorRecord es un record: se comprueban sus accesores, la igualdad por valor y los valores nulos. */
class AuthorRecordTest {

	private final AuthorRecord record = new AuthorRecord(1L, "Nombre", "Descripcion");

	@Test
	@DisplayName("conserva el id")
	void id() {
		assertEquals(1L, record.id());
	}

	@Test
	@DisplayName("conserva el nombre")
	void nombre() {
		assertEquals("Nombre", record.name());
	}

	@Test
	@DisplayName("conserva la descripción")
	void descripcion() {
		assertEquals("Descripcion", record.description());
	}

	@Test
	@DisplayName("dos records con los mismos valores son iguales")
	void igualdadPorValor() {
		assertEquals(new AuthorRecord(1L, "Nombre", "Descripcion"), record);
	}

	@Test
	@DisplayName("dos records con los mismos valores tienen el mismo hashCode")
	void hashCodePorValor() {
		assertEquals(new AuthorRecord(1L, "Nombre", "Descripcion").hashCode(), record.hashCode());
	}

	@Test
	@DisplayName("un id distinto hace distintos los records")
	void idDistinto() {
		assertNotEquals(new AuthorRecord(2L, "Nombre", "Descripcion"), record);
	}

	@Test
	@DisplayName("frontera: admite un id nulo")
	void idNulo() {
		assertNull(new AuthorRecord(null, "Nombre", "Descripcion").id());
	}
}
