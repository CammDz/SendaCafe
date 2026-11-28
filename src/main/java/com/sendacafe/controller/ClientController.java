package com.sendacafe.controller;

import com.sendacafe.model.CafeOrder;
import com.sendacafe.repository.CafeOrderRepository;
import com.sendacafe.repository.ProductRepository;
import com.sendacafe.model.*;
import com.sendacafe.repository.AppUserRepository;
import org.springframework.transaction.annotation.Transactional;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.core.Authentication;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/cliente")
public class ClientController {
    private final ProductRepository productRepository;
    private final CafeOrderRepository orderRepository;
    private final AppUserRepository userRepository;
    private final com.sendacafe.service.OrderWorkflowService workflow;

    public ClientController(ProductRepository productRepository,
                            CafeOrderRepository orderRepository,
                            AppUserRepository userRepository,
                            com.sendacafe.service.OrderWorkflowService workflow) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.workflow = workflow;
    }

    @GetMapping("/menu")
    public String menu(@RequestParam(required = false) String mesa, Model model) {
        model.addAttribute("products", productRepository.findByActiveTrueOrderByNameAsc());
        model.addAttribute("tableNumber", mesa == null ? "" : mesa);
        return "cliente/menu";
    }

    @PostMapping("/pedidos")
    @Transactional
    public String createOrder(@RequestParam String tableNumber,
                              HttpServletRequest request,
                              Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        try {
            Map<Long, Integer> quantities = new HashMap<>();
            request.getParameterMap().forEach((key, values) -> {
                if (key.startsWith("quantity_") && values.length > 0) {
                    try {
                        Long productId = Long.parseLong(key.substring("quantity_".length()));
                        int quantity = Integer.parseInt(values[0]);
                        quantities.put(productId, quantity);
                    } catch (NumberFormatException exception) {
                        throw new IllegalArgumentException("Las cantidades deben ser números enteros válidos.");
                    }
                }
            });

            CafeOrder order = createUnpaidOrder(authentication.getName(), tableNumber, quantities);
            redirectAttributes.addFlashAttribute("success",
                    "Pedido #" + order.getId() + " creado. Quedó registrado como RECIBIDO_SIN_PAGAR.");
            return "redirect:/cliente/pedidos";
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
            return "redirect:/cliente/menu";
        }
    }

    @GetMapping("/pedidos")
    public String orders(Authentication authentication, Model model) {
        model.addAttribute("orders",
                orderRepository.findByCustomer_UsernameOrderByCreatedAtDesc(authentication.getName()));
        return "cliente/orders";
    }
    @PostMapping("/pedidos/{id}/cancelar")
    public String cancelOrder(@PathVariable Long id,
                              @RequestParam(required = false) String reason,
                              Authentication authentication,
                              RedirectAttributes redirect) {
        try {
            // Solo se admite cancelar antes de que el Barista inicie la preparación.
            workflow.cancelByCustomer(id, authentication.getName(), reason);
            redirect.addFlashAttribute("success", "Pedido #" + id + " cancelado correctamente.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/cliente/pedidos";
    }

    private CafeOrder createUnpaidOrder(String username, String tableNumber, Map<Long, Integer> quantities) {
        if (tableNumber == null || tableNumber.isBlank() || tableNumber.trim().length() > 30) {
            throw new IllegalArgumentException("Indica una mesa de 1 a 30 caracteres.");
        }

        AppUser customer = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el usuario."));
        if (customer.getRole() != Role.CLIENTE || !customer.isActive()) {
            throw new IllegalArgumentException("Solo un Cliente activo puede crear pedidos.");
        }

        CafeOrder order = new CafeOrder(customer, tableNumber.trim());
        for (Map.Entry<Long, Integer> entry : quantities.entrySet()) {
            Integer quantity = entry.getValue();
            if (quantity == null || quantity < 0) {
                throw new IllegalArgumentException("Las cantidades no pueden ser negativas ni nulas.");
            }
            if (quantity == 0) continue;
            if (quantity > 20) {
                throw new IllegalArgumentException("La cantidad máxima por producto es 20.");
            }

            CafeProduct product = productRepository.findById(entry.getKey())
                    .orElseThrow(() -> new IllegalArgumentException("Uno de los productos ya no existe."));
            if (!product.isActive()) {
                throw new IllegalArgumentException("El producto " + product.getName() + " no está disponible.");
            }
            order.addItem(new OrderItem(product.getName(), product.getPrice(), quantity, product.getPreparationArea()));
        }

        if (order.getItems().isEmpty()) {
            throw new IllegalArgumentException("Selecciona al menos un producto para crear el pedido.");
        }
        return orderRepository.save(order);
    }
}
