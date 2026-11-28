package com.sendacafe;

import com.sendacafe.model.*;
import com.sendacafe.repository.AppUserRepository;
import com.sendacafe.repository.CafeOrderRepository;
import com.sendacafe.service.OrderWorkflowService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderWorkflowServiceTest {
    @Mock CafeOrderRepository orders;
    @Mock AppUserRepository users;
    private OrderWorkflowService workflow;
    private CafeOrder order;
    private AppUser cashier;
    private AppUser barista;
    private AppUser waiter;

    @BeforeEach
    void setUp() {
        workflow = new OrderWorkflowService(orders, users);
        AppUser customer = new AppUser("cliente", "hash", "Cliente", Role.CLIENTE, true);
        cashier = new AppUser("cajero", "hash", "Cajero", Role.CAJERO, true);
        barista = new AppUser("barista", "hash", "Barista", Role.BARISTA, true);
        waiter = new AppUser("mesero", "hash", "Mesero", Role.MESERO, true);
        order = new CafeOrder(customer, "Mesa 02");
        order.addItem(new OrderItem("Capuchino", new BigDecimal("6500"), 1));
        lenient().when(orders.findByIdForUpdate(1L)).thenReturn(Optional.of(order));
    }

    @Test
    void completeFlowMustFollowTheFiveStatuses() {
        when(users.findByUsername("cajero")).thenReturn(Optional.of(cashier));
        when(users.findByUsername("barista")).thenReturn(Optional.of(barista));
        when(users.findByUsername("mesero")).thenReturn(Optional.of(waiter));

        workflow.confirmPayment(1L, "cajero", PaymentMethod.EFECTIVO);
        assertEquals(OrderStatus.PAGADO, order.getStatus());
        workflow.startPreparation(1L, "barista");
        assertEquals(OrderStatus.EN_PREPARACION, order.getStatus());
        workflow.markReady(1L, "barista");
        assertEquals(OrderStatus.LISTO_PARA_ENTREGA, order.getStatus());
        workflow.confirmDelivery(1L, "mesero");
        assertEquals(OrderStatus.ENTREGADO, order.getStatus());
        assertEquals(cashier, order.getCashier());
        assertEquals(barista, order.getBarista());
        assertEquals(waiter, order.getWaiter());
    }

    @Test
    void baristaCannotStartAnOrderBeforePayment() {
        when(users.findByUsername("barista")).thenReturn(Optional.of(barista));
        assertThrows(IllegalStateException.class, () -> workflow.startPreparation(1L, "barista"));
        assertEquals(OrderStatus.RECIBIDO_SIN_PAGAR, order.getStatus());
    }

    @Test
    void cashierRoleIsVerifiedAgainInTheService() {
        when(users.findByUsername("barista")).thenReturn(Optional.of(barista));
        assertThrows(IllegalArgumentException.class,
                () -> workflow.confirmPayment(1L, "barista", PaymentMethod.EFECTIVO));
        assertEquals(OrderStatus.RECIBIDO_SIN_PAGAR, order.getStatus());
    }
}
