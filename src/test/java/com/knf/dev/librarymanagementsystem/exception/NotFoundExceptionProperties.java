package com.knf.dev.librarymanagementsystem.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;

/** NotFoundException conserva cualquier mensaje. */
class NotFoundExceptionProperties {

  @Property(tries = 100)
  void conservaCualquierMensaje(@ForAll String mensaje) {
    assertEquals(mensaje, new NotFoundException(mensaje).getMessage());
  }
}
