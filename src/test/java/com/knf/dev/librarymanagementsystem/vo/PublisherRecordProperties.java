package com.knf.dev.librarymanagementsystem.vo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;

/** PublisherRecord con valores aleatorios en todos sus componentes. */
class PublisherRecordProperties {

  @Property(tries = 50)
  void conservaElNombre(@ForAll Long id, @ForAll String name) {
    assertEquals(name, new PublisherRecord(id, name).name());
  }

  @Property(tries = 50)
  void dosRecordsConLosMismosValoresSonIguales(@ForAll Long id, @ForAll String name) {
    assertEquals(new PublisherRecord(id, name), new PublisherRecord(id, name));
  }

  @Property(tries = 50)
  void dosRecordsConLosMismosValoresTienenElMismoHashCode(@ForAll Long id, @ForAll String name) {
    assertEquals(new PublisherRecord(id, name).hashCode(), new PublisherRecord(id, name).hashCode());
  }
}
