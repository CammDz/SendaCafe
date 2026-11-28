package com.sendacafe.controller;

import com.sendacafe.model.OrderStatus;
import com.sendacafe.model.PaymentMethod;
import com.sendacafe.repository.CafeOrderRepository;
import com.sendacafe.service.OrderWorkflowService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.core.Authentication;

@Controller
@RequestMapping("/cajero")
public class CashierController {
    private final CafeOrderRepository orderRepository;
    private final OrderWorkflowService workflow;

    public CashierController(CafeOrderRepository orderRepository, OrderWorkflowService workflow) {
        this.orderRepository = orderRepository;
        this.workflow = workflow;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("orders", orderRepository.findByStatusOrderByCreatedAtAsc(OrderStatus.RECIBIDO_SIN_PAGAR));
        model.addAttribute("paymentMethods", PaymentMethod.values());
        model.addAttribute("pendingCount", orderRepository.countByStatus(OrderStatus.RECIBIDO_SIN_PAGAR));
        return "cajero/dashboard";
    }

    @PostMapping("/pedidos/{id}/pagar")
    public String pay(@PathVariable Long id, @RequestParam PaymentMethod paymentMethod,
                      Authentication authentication, RedirectAttributes redirect) {
        try {
            workflow.confirmPayment(id, authentication.getName(), paymentMethod);
            redirect.addFlashAttribute("success", "Pedido #" + id + " pagado y enviado a la cola de preparación.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/cajero/dashboard";
    }
}
