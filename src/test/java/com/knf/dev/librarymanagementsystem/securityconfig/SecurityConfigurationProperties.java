package com.knf.dev.librarymanagementsystem.securityconfig;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import com.knf.dev.librarymanagementsystem.service.UserService;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.AlphaChars;
import net.jqwik.api.constraints.StringLength;

/** SecurityConfiguration con contraseñas y usuarios aleatorios (BCrypt es lento: pocas iteraciones). */
class SecurityConfigurationProperties {

  @Property(tries = 10)
  void cualquierContrasenaCoincideConSuCodificacion(
      @ForAll @AlphaChars @StringLength(max = 50) String password) {
    BCryptPasswordEncoder encoder = new SecurityConfiguration().passwordEncoder();

    assertTrue(encoder.matches(password, encoder.encode(password)));
  }

  @Property(tries = 10)
  void cualquierUsuarioConSuContrasenaSeAutentica(
      @ForAll @AlphaChars @StringLength(min = 1, max = 30) String email,
      @ForAll @AlphaChars @StringLength(min = 1, max = 30) String password) {
    UserService userService = mock(UserService.class);
    SecurityConfiguration configuration = new SecurityConfiguration();
    ReflectionTestUtils.setField(configuration, "userService", userService);
    BCryptPasswordEncoder encoder = configuration.passwordEncoder();
    when(userService.loadUserByUsername(email))
        .thenReturn(User.withUsername(email).password(encoder.encode(password)).authorities("ROLE_USER").build());

    assertTrue(configuration.authenticationProvider()
        .authenticate(new UsernamePasswordAuthenticationToken(email, password)).isAuthenticated());
  }
}
