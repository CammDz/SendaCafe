package com.sendacafe.config;

import com.sendacafe.model.AppUser;
import com.sendacafe.model.CafeProduct;
import com.sendacafe.model.Role;
import com.sendacafe.model.PreparationArea;
import com.sendacafe.repository.AppUserRepository;
import com.sendacafe.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

@Configuration
@Profile("!clevercloud")
public class DataInitializer {
    @Bean
    CommandLineRunner loadDemoData(AppUserRepository users,
                                   ProductRepository products,
                                   PasswordEncoder encoder) {
        return args -> {
            // Mantiene disponibles las cinco cuentas de demostración incluso si
            // la base de datos ya existía y contenía otros usuarios.
            String demoPassword = encoder.encode("SendaCafe2026!");
            ensureDemoUser(users, "admin", demoPassword, "Administrador Senda Café", Role.ADMINISTRADOR);
            ensureDemoUser(users, "cliente", demoPassword, "Cliente de demostración", Role.CLIENTE);
            ensureDemoUser(users, "cajero", demoPassword, "Cajero de demostración", Role.CAJERO);
            ensureDemoUser(users, "barista", demoPassword, "Barista de demostración", Role.BARISTA);
            ensureDemoUser(users, "mesero", demoPassword, "Mesero de demostración", Role.MESERO);

            if (products.count() == 0) {
                products.save(new CafeProduct("Café americano", "Café espresso diluido en agua caliente.", new BigDecimal("4500"), true));
                products.save(new CafeProduct("Capuchino", "Espresso con leche vaporizada y espuma.", new BigDecimal("6500"), true));
                products.save(new CafeProduct("Latte", "Espresso suave con leche vaporizada.", new BigDecimal("7000"), true));
                products.save(new CafeProduct("Chocolate caliente", "Bebida de chocolate preparada con leche.", new BigDecimal("6000"), true));
                products.save(new CafeProduct("Croissant", "Croissant de mantequilla.", new BigDecimal("5000"), true, PreparationArea.COCINA));
                products.save(new CafeProduct("Empanada", "Empanada de carne horneada.", new BigDecimal("3500"), true, PreparationArea.COCINA));
            }

            System.out.println("SendaCafe: cuentas de demostración verificadas (admin, cliente, cajero, barista, mesero).");
        };
    }

    private void ensureDemoUser(AppUserRepository users, String username, String encodedPassword,
                                String fullName, Role role) {
        AppUser user = users.findByUsername(username).orElse(null);
        if (user == null) {
            users.save(new AppUser(username, encodedPassword, fullName, role, true));
            return;
        }
        // Las cuentas reservadas de demostración conservan usuario/rol/clave conocidos.
        // Esto no modifica las cuentas creadas por los integrantes o clientes.
        user.setPassword(encodedPassword);
        user.setRole(role);
        // Se conserva el estado activo/inactivo que haya decidido el Administrador.
        users.save(user);
    }
}
