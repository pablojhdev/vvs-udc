package com.knf.dev.librarymanagementsystem.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.StringLength;

/** User con datos aleatorios en todos sus campos. */
class UserProperties {

  private static User usuario(String firstName, String lastName, String email, String password) {
    return new User(firstName, lastName, email, password, new ArrayList<>());
  }

  @Property(tries = 50)
  void constructorConservaElNombre(@ForAll @StringLength(max = 255) String firstName) {
    assertEquals(firstName, usuario(firstName, "L", "e@x", "p").getFirstName());
  }

  @Property(tries = 50)
  void constructorConservaElApellido(@ForAll @StringLength(max = 255) String lastName) {
    assertEquals(lastName, usuario("F", lastName, "e@x", "p").getLastName());
  }

  @Property(tries = 50)
  void constructorConservaElEmail(@ForAll @StringLength(max = 255) String email) {
    assertEquals(email, usuario("F", "L", email, "p").getEmail());
  }

  @Property(tries = 50)
  void constructorConservaElPassword(@ForAll @StringLength(max = 255) String password) {
    assertEquals(password, usuario("F", "L", "e@x", password).getPassword());
  }

  @Property(tries = 50)
  void setIdConservaElValor(@ForAll Long id) {
    User user = new User();

    user.setId(id);

    assertEquals(id, user.getId());
  }

  @Property(tries = 30)
  void setRolesConNRolesTieneTamanoN(@ForAll @IntRange(min = 0, max = 20) int n) {
    User user = new User();
    List<Role> roles = new ArrayList<>();
    for (int i = 0; i < n; i++) {
      roles.add(new Role("ROLE_" + i));
    }

    user.setRoles(roles);

    assertEquals(n, user.getRoles().size());
  }
}
