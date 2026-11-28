package com.sendacafe;

import com.sendacafe.model.*;
import com.sendacafe.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test") @Transactional
class SprintThreeTests {
    @Autowired MockMvc mvc;
    @Autowired AppUserRepository users;
    @Autowired CafeOrderRepository orders;
    @Autowired ProductRepository products;
    @Autowired PasswordEncoder encoder;

    @Test void loginProvidesLandingAndPublicClientRegistration() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Volver a la página de inicio")));
        mvc.perform(get("/registro")).andExpect(status().isOk());
        mvc.perform(post("/registro").with(csrf()).param("fullName", "Cliente Nuevo").param("username", "cliente_nuevo")
            .param("password", "ClaveNueva123").param("confirmPassword", "ClaveNueva123"))
            .andExpect(redirectedUrl("/login"));
        AppUser created = users.findByUsername("cliente_nuevo").orElseThrow();
        assertThat(created.getRole()).isEqualTo(Role.CLIENTE);
        assertThat(encoder.matches("ClaveNueva123", created.getPassword())).isTrue();
    }

    @Test void duplicateUsernameAndMismatchedPasswordsAreRejected() throws Exception {
        mvc.perform(post("/registro").with(csrf()).param("fullName", "Otro Cliente").param("username", "admin")
            .param("password", "ClaveNueva123").param("confirmPassword", "ClaveNueva123"))
            .andExpect(redirectedUrl("/registro"));
        mvc.perform(post("/registro").with(csrf()).param("fullName", "Otro Cliente").param("username", "cliente_distinto")
            .param("password", "ClaveNueva123").param("confirmPassword", "NoCoincide123"))
            .andExpect(redirectedUrl("/registro"));
        assertThat(users.findByUsername("cliente_distinto")).isEmpty();
    }

    @Test void administratorCanCreateStaffButClientCannotOpenAdminForm() throws Exception {
        mvc.perform(get("/admin/users/new").with(user("cliente").roles("CLIENTE"))).andExpect(status().isForbidden());
        mvc.perform(post("/admin/users/create").with(user("admin").roles("ADMINISTRADOR")).with(csrf())
            .param("fullName", "Barista Nuevo").param("username", "barista_nuevo").param("password", "ClaveBarista123")
            .param("confirmPassword", "ClaveBarista123").param("role", "BARISTA"))
            .andExpect(redirectedUrl("/admin/users"));
        assertThat(users.findByUsername("barista_nuevo").orElseThrow().getRole()).isEqualTo(Role.BARISTA);
    }

    @Test void cancellationOnlyBeforePreparationAndOnlyByOwner() throws Exception {
        CafeProduct product = products.save(new CafeProduct("Producto cancelable", "demo", new BigDecimal("10000"), true));
        mvc.perform(post("/cliente/pedidos").with(user("cliente").roles("CLIENTE")).with(csrf()).param("tableNumber", "Mesa 1").param("quantity_"+product.getId(), "1"));
        CafeOrder order = orders.findByCustomer_UsernameOrderByCreatedAtDesc("cliente").getFirst();
        mvc.perform(post("/cliente/pedidos/"+order.getId()+"/cancelar").with(user("otro").roles("CLIENTE")).with(csrf()))
            .andExpect(redirectedUrl("/cliente/pedidos"));
        assertThat(orders.findById(order.getId()).orElseThrow().getStatus()).isEqualTo(OrderStatus.RECIBIDO_SIN_PAGAR);
        mvc.perform(post("/cliente/pedidos/"+order.getId()+"/cancelar").with(user("cliente").roles("CLIENTE")).with(csrf()).param("reason", "Me equivoqué"))
            .andExpect(redirectedUrl("/cliente/pedidos"));
        CafeOrder cancelled = orders.findById(order.getId()).orElseThrow();
        assertThat(cancelled.getStatus()).isEqualTo(OrderStatus.CANCELADO);
        assertThat(cancelled.getCancellationReason()).isEqualTo("Me equivoqué");
        assertThat(cancelled.getCancelledAt()).isNotNull();
    }

    @Test void cancellationIsRejectedAfterPreparationHasStarted() throws Exception {
        CafeProduct product = products.save(new CafeProduct("Producto en preparación", "demo", new BigDecimal("10000"), true));
        mvc.perform(post("/cliente/pedidos").with(user("cliente").roles("CLIENTE")).with(csrf()).param("tableNumber", "Mesa 2").param("quantity_"+product.getId(), "1"));
        CafeOrder order = orders.findByCustomer_UsernameOrderByCreatedAtDesc("cliente").getFirst();
        order.confirmPayment(PaymentMethod.EFECTIVO, users.findByUsername("cajero").orElseThrow(), java.time.LocalDateTime.now());
        order.startPreparation(users.findByUsername("barista").orElseThrow(), java.time.LocalDateTime.now());
        orders.save(order);
        mvc.perform(post("/cliente/pedidos/"+order.getId()+"/cancelar").with(user("cliente").roles("CLIENTE")).with(csrf()))
            .andExpect(redirectedUrl("/cliente/pedidos"));
        assertThat(orders.findById(order.getId()).orElseThrow().getStatus()).isEqualTo(OrderStatus.EN_PREPARACION);
    }

    @Test void authenticatedOrderApiReturnsJsonAndDeniesOtherClients() throws Exception {
        CafeProduct product = products.save(new CafeProduct("API Café", "demo", new BigDecimal("5000"), true));
        mvc.perform(post("/cliente/pedidos").with(user("cliente").roles("CLIENTE")).with(csrf()).param("tableNumber", "Mesa API").param("quantity_"+product.getId(), "1"));
        CafeOrder order = orders.findByCustomer_UsernameOrderByCreatedAtDesc("cliente").getFirst();
        mvc.perform(get("/api/v1/pedidos/"+order.getId()+"/estado").with(user("cliente").roles("CLIENTE")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("RECIBIDO_SIN_PAGAR"));
        mvc.perform(get("/api/v1/pedidos/"+order.getId()+"/estado").with(user("otro").roles("CLIENTE")))
            .andExpect(status().isForbidden());
    }

    @Test void qrPageAndAdminReportAreProtectedForAdministrator() throws Exception {
        mvc.perform(get("/admin/codigo-qr").with(user("admin").roles("ADMINISTRADOR"))).andExpect(status().isOk());
        mvc.perform(get("/admin/reportes").with(user("admin").roles("ADMINISTRADOR"))).andExpect(status().isOk());
    }
}
