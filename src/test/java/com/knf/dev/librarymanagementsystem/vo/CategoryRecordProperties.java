package com.knf.dev.librarymanagementsystem.vo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;

/** CategoryRecord con valores aleatorios en todos sus componentes. */
class CategoryRecordProperties {

  @Property(tries = 50)
  void conservaElNombre(@ForAll Long id, @ForAll String name) {
    assertEquals(name, new CategoryRecord(id, name).name());
  }

  @Property(tries = 50)
  void dosRecordsConLosMismosValoresSonIguales(@ForAll Long id, @ForAll String name) {
    assertEquals(new CategoryRecord(id, name), new CategoryRecord(id, name));
  }

  @Property(tries = 50)
  void dosRecordsConLosMismosValoresTienenElMismoHashCode(@ForAll Long id, @ForAll String name) {
    assertEquals(new CategoryRecord(id, name).hashCode(), new CategoryRecord(id, name).hashCode());
  }
}
