package com.knf.dev.librarymanagementsystem.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.StringLength;

/** Role con nombres e ids aleatorios. */
class RoleProperties {

  @Property(tries = 50)
  void constructorConservaElNombre(@ForAll @StringLength(max = 255) String name) {
    assertEquals(name, new Role(name).getName());
  }

  @Property(tries = 50)
  void setNameConservaElValor(@ForAll @StringLength(max = 255) String name) {
    Role role = new Role();

    role.setName(name);

    assertEquals(name, role.getName());
  }

  @Property(tries = 50)
  void setIdConservaElValor(@ForAll Long id) {
    Role role = new Role();

    role.setId(id);

    assertEquals(id, role.getId());
  }
}
