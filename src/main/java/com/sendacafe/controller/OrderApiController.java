package com.sendacafe.controller;

import com.sendacafe.model.CafeOrder;
import com.sendacafe.repository.CafeOrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/pedidos")
public class OrderApiController {
    private final CafeOrderRepository orders;

    public OrderApiController(CafeOrderRepository orders) { this.orders = orders; }

    /** API REST de consulta de estado. Los clientes solo consultan sus propios pedidos. */
    @GetMapping("/{id}/estado")
    public Map<String, Object> status(@PathVariable Long id, Authentication authentication) {
        CafeOrder order = orders.findWithCustomerById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));
        boolean isClient = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_CLIENTE"));
        boolean isAllowedStaff = authentication.getAuthorities().stream().anyMatch(a ->
                a.getAuthority().equals("ROLE_ADMINISTRADOR") || a.getAuthority().equals("ROLE_CAJERO")
                || a.getAuthority().equals("ROLE_BARISTA") || a.getAuthority().equals("ROLE_MESERO"));
        if (isClient && !order.getCustomer().getUsername().equals(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puedes consultar pedidos de otro cliente");
        }
        if (!isClient && !isAllowedStaff) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tienes permiso para consultar pedidos");
        }
        return Map.of(
                "id", order.getId(),
                "estado", order.getStatus().name(),
                "mesa", order.getTableNumber(),
                "subtotal", order.getSubtotal(),
                "servicio", order.getServiceCharge(),
                "total", order.getTotal(),
                "fechaCreacion", order.getCreatedAt().toString(),
                "fechaInicioPreparacion", order.getPreparationStartedAt() == null ? "" : order.getPreparationStartedAt().toString(),
                "fechaListo", order.getReadyAt() == null ? "" : order.getReadyAt().toString()
        );
    }
}
