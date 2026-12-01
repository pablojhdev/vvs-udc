package com.knf.dev.librarymanagementsystem.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.StringLength;

/** Category con datos aleatorios: nombres de hasta 50 caracteres (longitud de la columna). */
class CategoryProperties {

  @Property(tries = 50)
  void constructorConservaElNombre(@ForAll @StringLength(max = 50) String name) {
    assertEquals(name, new Category(name).getName());
  }

  @Property(tries = 30)
  void constructorDejaBooksVacio(@ForAll @StringLength(max = 50) String name) {
    assertTrue(new Category(name).getBooks().isEmpty());
  }

  @Property(tries = 50)
  void setNameConservaElValor(@ForAll @StringLength(max = 50) String name) {
    Category category = new Category();

    category.setName(name);

    assertEquals(name, category.getName());
  }

  @Property(tries = 50)
  void setIdConservaElValor(@ForAll Long id) {
    Category category = new Category();

    category.setId(id);

    assertEquals(id, category.getId());
  }

  @Property(tries = 30)
  void setBooksConNLibrosDistintosTieneTamanoN(@ForAll @IntRange(min = 0, max = 20) int n) {
    Category category = new Category("C");
    Set<Book> books = new HashSet<>();
    for (int i = 0; i < n; i++) {
      books.add(new Book("ISBN-" + i, "Libro " + i, "S" + i, "d"));
    }

    category.setBooks(books);

    assertEquals(n, category.getBooks().size());
  }
}
