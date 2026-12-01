package com.knf.dev.librarymanagementsystem.constant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import net.jqwik.api.Assume;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;

/** Item.getItemByValue con valores aleatorios. */
class ItemProperties {

  @Property(tries = 100)
  void unTextoQueNoEsNombreNiFicheroDevuelveVacio(@ForAll String value) {
    Assume.that(!value.startsWith("all-") && !value.endsWith("-List.csv"));

    assertTrue(Item.getItemByValue(value).isEmpty());
  }

  @Property(tries = 20)
  void buscarPorElNombreDeCualquierItemDevuelveEseItem(@ForAll Item item) {
    assertEquals(Optional.of(item), Item.getItemByValue(item.getName()));
  }

  @Property(tries = 20)
  void buscarPorElFicheroDeCualquierItemDevuelveEseItem(@ForAll Item item) {
    assertEquals(Optional.of(item), Item.getItemByValue(item.getFileName()));
  }
}
