package com.knf.dev.librarymanagementsystem.vo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** CategoryRecord es un record: se comprueban sus accesores, la igualdad por valor y los valores nulos. */
class CategoryRecordTest {

	private final CategoryRecord record = new CategoryRecord(1L, "Nombre");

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
	@DisplayName("dos records con los mismos valores son iguales")
	void igualdadPorValor() {
		assertEquals(new CategoryRecord(1L, "Nombre"), record);
	}

	@Test
	@DisplayName("dos records con los mismos valores tienen el mismo hashCode")
	void hashCodePorValor() {
		assertEquals(new CategoryRecord(1L, "Nombre").hashCode(), record.hashCode());
	}

	@Test
	@DisplayName("un id distinto hace distintos los records")
	void idDistinto() {
		assertNotEquals(new CategoryRecord(2L, "Nombre"), record);
	}

	@Test
	@DisplayName("frontera: admite un id nulo")
	void idNulo() {
		assertNull(new CategoryRecord(null, "Nombre").id());
	}
}
