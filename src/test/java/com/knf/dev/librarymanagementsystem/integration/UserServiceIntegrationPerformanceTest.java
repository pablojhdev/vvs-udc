package com.knf.dev.librarymanagementsystem.integration;

import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.knf.dev.librarymanagementsystem.entity.Role;
import com.knf.dev.librarymanagementsystem.entity.User;
import com.knf.dev.librarymanagementsystem.repository.UserRepository;
import com.knf.dev.librarymanagementsystem.service.UserService;
import com.knf.dev.librarymanagementsystem.support.JetmSupport;

import etm.core.monitor.EtmMonitor;
import etm.core.monitor.EtmPoint;
import etm.core.renderer.SimpleTextRenderer;

@SpringBootTest
@Transactional
class UserServiceIntegrationPerformanceTest {

  private static final String PUNTO = "integration.loadUserByUsername.roles=10";

  @Autowired
  private UserService userService;

  @Autowired
  private UserRepository userRepository;

  @BeforeEach
  void sinUsuarios() {
    userRepository.deleteAll();
  }

  @Test
  void testMeasureLoadUserByUsernameAgainstH2() {
    List<Role> roles = new ArrayList<>();
    for (int i = 0; i < 10; i++) {
      roles.add(new Role("ROLE_" + i));
    }
    userRepository.save(new User("Samu", "Test", "rend@test.com", "pwd", roles));
    EtmMonitor monitor = JetmSupport.monitor();
    for (int i = 0; i < 10; i++) {
      EtmPoint point = monitor.createPoint(PUNTO);
      try {
        userService.loadUserByUsername("rend@test.com");
      } finally {
        point.collect();
      }
    }
    StringWriter buffer = new StringWriter();
    monitor.render(new SimpleTextRenderer(buffer));
    System.out.println(buffer);

    JetmSupport.assertAverageBelow(monitor, PUNTO, JetmSupport.INTEGRACION_MAX_MS);
  }
}