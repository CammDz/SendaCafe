package com.sendacafe;

import com.sendacafe.model.Role;
import com.sendacafe.repository.AppUserRepository;
import com.sendacafe.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class SendaCafeApplicationTests {
    @Autowired
    private AppUserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Test
    void loadsTheFiveSystemRolesAndDemoCatalog() {
        assertThat(userRepository.count()).isEqualTo(5);
        for (Role role : Role.values()) {
            assertThat(userRepository.findAll())
                    .anyMatch(user -> user.getRole() == role && user.isActive());
        }
        assertThat(productRepository.countByActiveTrue()).isGreaterThanOrEqualTo(1);
    }
}
