package com.sendacafe.service;

import com.sendacafe.model.*;
import com.sendacafe.repository.AppUserRepository;
import com.sendacafe.repository.CafeOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class OrderWorkflowService {
    private final CafeOrderRepository orderRepository;
    private final AppUserRepository userRepository;

    public OrderWorkflowService(CafeOrderRepository orderRepository, AppUserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void confirmPayment(Long orderId, String username, PaymentMethod method) {
        AppUser cashier = requireStaff(username, Role.CAJERO);
        CafeOrder order = lockOrder(orderId);
        order.confirmPayment(method, cashier, LocalDateTime.now());
        orderRepository.save(order);
    }

    @Transactional
    public void startPreparation(Long orderId, String username) {
        AppUser barista = requireStaff(username, Role.BARISTA);
        CafeOrder order = lockOrder(orderId);
        order.startPreparation(barista, LocalDateTime.now());
        orderRepository.save(order);
    }

    @Transactional
    public void markReady(Long orderId, String username) {
        AppUser barista = requireStaff(username, Role.BARISTA);
        CafeOrder order = lockOrder(orderId);
        order.markReady(barista, LocalDateTime.now());
        orderRepository.save(order);
    }

    @Transactional
    public void confirmDelivery(Long orderId, String username) {
        AppUser waiter = requireStaff(username, Role.MESERO);
        CafeOrder order = lockOrder(orderId);
        order.confirmDelivery(waiter, LocalDateTime.now());
        orderRepository.save(order);
    }

    @Transactional
    public void cancelByCustomer(Long orderId, String username, String reason) {
        AppUser customer = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró la cuenta del Cliente."));
        if (!customer.isActive() || customer.getRole() != Role.CLIENTE) {
            throw new IllegalArgumentException("Solo un Cliente activo puede cancelar pedidos.");
        }
        CafeOrder order = lockOrder(orderId);
        if (!order.getCustomer().getUsername().equals(username)) {
            throw new IllegalArgumentException("No puedes cancelar un pedido que pertenece a otro cliente.");
        }
        order.cancel(reason, LocalDateTime.now());
        orderRepository.save(order);
    }

    private CafeOrder lockOrder(Long id) {
        return orderRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new IllegalArgumentException("No existe el pedido #" + id + "."));
    }

    private AppUser requireStaff(String username, Role expectedRole) {
        AppUser staff = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró la cuenta del empleado."));
        if (!staff.isActive() || staff.getRole() != expectedRole) {
            throw new IllegalArgumentException("La cuenta no tiene permisos para realizar esta operación.");
        }
        return staff;
    }
}
