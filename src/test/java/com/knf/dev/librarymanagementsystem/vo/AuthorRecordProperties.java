package com.knf.dev.librarymanagementsystem.vo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;

/** AuthorRecord con valores aleatorios en todos sus componentes. */
class AuthorRecordProperties {

  @Property(tries = 50)
  void conservaElNombre(@ForAll Long id, @ForAll String name, @ForAll String description) {
    assertEquals(name, new AuthorRecord(id, name, description).name());
  }

  @Property(tries = 50)
  void dosRecordsConLosMismosValoresSonIguales(@ForAll Long id, @ForAll String name, @ForAll String description) {
    assertEquals(new AuthorRecord(id, name, description), new AuthorRecord(id, name, description));
  }

  @Property(tries = 50)
  void dosRecordsConLosMismosValoresTienenElMismoHashCode(@ForAll Long id, @ForAll String name, @ForAll String description) {
    assertEquals(new AuthorRecord(id, name, description).hashCode(), new AuthorRecord(id, name, description).hashCode());
  }
}
