package com.knf.dev.librarymanagementsystem.constant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ItemTest {

	@Nested
	@DisplayName("getItemByValue")
	class GetItemByValue {

		@ParameterizedTest(name = "{0} -> {1}")
		@CsvSource({"all-book, BOOK", "all-category, CATEGORY", "all-publisher, PUBLISHER", "all-author, AUTHOR"})
		@DisplayName("encuentra el item por su nombre")
		void porNombre(String value, Item esperado) {
			assertEquals(Optional.of(esperado), Item.getItemByValue(value));
		}

		@ParameterizedTest(name = "{0} -> {1}")
		@CsvSource({"Book-List.csv, BOOK", "Category-List.csv, CATEGORY", "Publisher-List.csv, PUBLISHER",
				"Author-List.csv, AUTHOR"})
		@DisplayName("encuentra el item por su nombre de fichero")
		void porFichero(String value, Item esperado) {
			assertEquals(Optional.of(esperado), Item.getItemByValue(value));
		}

		@ParameterizedTest(name = "\"{0}\"")
		@NullAndEmptySource
		@ValueSource(strings = {"desconocido", "ALL-BOOK", "all-book ", "BOOK", "Book-List"})
		@DisplayName("valores fuera de la partición válida devuelven vacío")
		void desconocido(String value) {
			assertTrue(Item.getItemByValue(value).isEmpty());
		}
	}

	@ParameterizedTest(name = "{0}")
	@EnumSource(Item.class)
	@DisplayName("el nombre de fichero es el nombre del item en CSV")
	void ficheroCsv(Item item) {
		assertTrue(item.getFileName().endsWith("-List.csv"));
	}

	@ParameterizedTest(name = "{0}")
	@EnumSource(Item.class)
	@DisplayName("el nombre empieza por all-")
	void nombre(Item item) {
		assertTrue(item.getName().startsWith("all-"));
	}

	@Test
	@DisplayName("hay exactamente cuatro items exportables")
	void cuatroItems() {
		assertEquals(4, Item.values().length);
	}
}
