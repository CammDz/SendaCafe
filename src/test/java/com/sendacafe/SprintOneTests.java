package com.sendacafe;

import com.sendacafe.model.*;
import com.sendacafe.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SprintOneTests {
    @Autowired MockMvc mvc;
    @Autowired ProductRepository products;
    @Autowired CafeOrderRepository orders;
    @Autowired AppUserRepository users;

    @ParameterizedTest
    @CsvSource({"admin,ADMINISTRADOR,/admin/dashboard", "cliente,CLIENTE,/cliente/menu", "cajero,CAJERO,/cajero/dashboard", "barista,BARISTA,/barista/dashboard", "mesero,MESERO,/mesero/dashboard"})
    void fiveRolesAuthenticateAndHaveIsolatedRoutes(String name, String role, String ownRoute) throws Exception {
        mvc.perform(post("/login").with(csrf()).param("username", name).param("password", "SendaCafe2026!"))
            .andExpect(authenticated().withUsername(name)).andExpect(redirectedUrl("/dashboard"));
        mvc.perform(get("/dashboard").with(user(name).roles(role))).andExpect(redirectedUrl(ownRoute));
        for (String path : new String[]{"/admin/dashboard", "/cliente/menu", "/cajero/dashboard", "/barista/dashboard", "/mesero/dashboard"}) {
            mvc.perform(get(path).with(user(name).roles(role))).andExpect(status().is(path.equals(ownRoute) ? 200 : 403));
        }
    }

    @Test void publicLandingAndProtectedRoutesAndCsrf() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
        mvc.perform(get("/admin/products")).andExpect(status().is3xxRedirection());
        mvc.perform(post("/cliente/pedidos").with(user("cliente").roles("CLIENTE")).param("tableNumber", "1"))
            .andExpect(status().isForbidden());
        mvc.perform(post("/login").with(csrf()).param("username", "admin").param("password", "incorrecta"))
            .andExpect(unauthenticated()).andExpect(redirectedUrl("/login?error"));
    }

    @Test void catalogCrudAndUserDeactivation() throws Exception {
        mvc.perform(get("/admin/products/new").with(user("admin").roles("ADMINISTRADOR"))).andExpect(status().isOk());
        mvc.perform(get("/admin/users").with(user("admin").roles("ADMINISTRADOR"))).andExpect(status().isOk());
        mvc.perform(post("/admin/products/save").with(user("admin").roles("ADMINISTRADOR")).with(csrf())
            .param("name", "Prueba").param("description", "Demo").param("price", "7500.00")).andExpect(redirectedUrl("/admin/products"));
        CafeProduct product = products.findAll().stream().filter(p -> p.getName().equals("Prueba")).findFirst().orElseThrow();
        mvc.perform(get("/admin/products/" + product.getId() + "/edit").with(user("admin").roles("ADMINISTRADOR"))).andExpect(status().isOk());
        mvc.perform(post("/admin/products/save").with(user("admin").roles("ADMINISTRADOR")).with(csrf())
            .param("id", product.getId().toString()).param("name", "Prueba editada").param("price", "8000.00"));
        assertThat(products.findById(product.getId()).orElseThrow().getPrice()).isEqualByComparingTo("8000");
        mvc.perform(post("/admin/products/" + product.getId() + "/toggle").with(user("admin").roles("ADMINISTRADOR")).with(csrf()));
        mvc.perform(get("/cliente/menu").with(user("cliente").roles("CLIENTE"))).andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Prueba editada"))));
        AppUser customer = users.findByUsername("cliente").orElseThrow();
        mvc.perform(post("/admin/users/" + customer.getId() + "/toggle").with(user("admin").roles("ADMINISTRADOR")).with(csrf()));
        mvc.perform(post("/login").with(csrf()).param("username", "cliente").param("password", "SendaCafe2026!"))
            .andExpect(unauthenticated());
        AppUser admin = users.findByUsername("admin").orElseThrow();
        mvc.perform(post("/admin/users/" + admin.getId() + "/toggle").with(user("admin").roles("ADMINISTRADOR")).with(csrf()));
        assertThat(admin.isActive()).isTrue();
    }

    @Test void orderUsesDatabasePricesAndOwnHistory() throws Exception {
        CafeProduct product = products.save(new CafeProduct("Especial", "Demo", new BigDecimal("4500.50"), true));
        mvc.perform(post("/cliente/pedidos").with(user("cliente").roles("CLIENTE")).with(csrf()).param("tableNumber", "Mesa 04")
            .param("quantity_" + product.getId(), "2").param("total", "1").param("status", "PAGADO"))
            .andExpect(redirectedUrl("/cliente/pedidos"));
        CafeOrder order = orders.findByCustomer_UsernameOrderByCreatedAtDesc("cliente").getFirst();
        assertThat(order.getSubtotal()).isEqualByComparingTo("9001.00");
        assertThat(order.getServiceCharge()).isEqualByComparingTo("900.10");
        assertThat(order.getTotal()).isEqualByComparingTo("9901.10");
        assertThat(order.getStatus()).isEqualTo(OrderStatus.RECIBIDO_SIN_PAGAR);
        mvc.perform(get("/cliente/pedidos").with(user("cliente").roles("CLIENTE"))).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Especial")));
        mvc.perform(get("/cliente/pedidos").with(user("otro").roles("CLIENTE"))).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Especial"))));
    }

    @ParameterizedTest @CsvSource({"-1", "21", "abc", "1.5", "999999999999999999"})
    void malformedQuantitiesNeverPersist(String quantity) throws Exception {
        long count = orders.count();
        Long id = products.findAll().getFirst().getId();
        mvc.perform(post("/cliente/pedidos").with(user("cliente").roles("CLIENTE")).with(csrf()).param("tableNumber", "4").param("quantity_"+id, quantity))
            .andExpect(redirectedUrl("/cliente/menu")).andExpect(flash().attributeExists("error"));
        assertThat(orders.count()).isEqualTo(count);
    }

    @Test void rejectsEmptyUnavailableAndOversizedTable() throws Exception {
        CafeProduct inactive = products.save(new CafeProduct("Inactivo", "", BigDecimal.TEN, false));
        for (String table : new String[]{"", "x".repeat(31), "Mesa 2"}) {
            mvc.perform(post("/cliente/pedidos").with(user("cliente").roles("CLIENTE")).with(csrf()).param("tableNumber", table).param("quantity_"+inactive.getId(), "1"))
                .andExpect(redirectedUrl("/cliente/menu")).andExpect(flash().attributeExists("error"));
        }
        mvc.perform(post("/cliente/pedidos").with(user("cliente").roles("CLIENTE")).with(csrf()).param("tableNumber", "1"))
            .andExpect(redirectedUrl("/cliente/menu")).andExpect(flash().attributeExists("error"));
        assertThat(orders.count()).isZero();
    }
}
