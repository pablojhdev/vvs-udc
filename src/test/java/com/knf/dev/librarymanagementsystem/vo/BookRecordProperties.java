package com.knf.dev.librarymanagementsystem.vo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;

/** BookRecord con valores aleatorios en todos sus componentes. */
class BookRecordProperties {

  @Property(tries = 50)
  void conservaElNombre(@ForAll Long id, @ForAll String isbn, @ForAll String name, @ForAll String serialName, @ForAll String description) {
    assertEquals(name, new BookRecord(id, isbn, name, serialName, description).name());
  }

  @Property(tries = 50)
  void dosRecordsConLosMismosValoresSonIguales(@ForAll Long id, @ForAll String isbn, @ForAll String name, @ForAll String serialName, @ForAll String description) {
    assertEquals(new BookRecord(id, isbn, name, serialName, description), new BookRecord(id, isbn, name, serialName, description));
  }

  @Property(tries = 50)
  void dosRecordsConLosMismosValoresTienenElMismoHashCode(@ForAll Long id, @ForAll String isbn, @ForAll String name, @ForAll String serialName, @ForAll String description) {
    assertEquals(new BookRecord(id, isbn, name, serialName, description).hashCode(), new BookRecord(id, isbn, name, serialName, description).hashCode());
  }
}
