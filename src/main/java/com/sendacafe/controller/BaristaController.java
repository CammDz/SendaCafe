package com.sendacafe.controller;

import com.sendacafe.model.OrderStatus;
import com.sendacafe.repository.CafeOrderRepository;
import com.sendacafe.service.OrderWorkflowService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.core.Authentication;
import java.util.List;

@Controller
@RequestMapping("/barista")
public class BaristaController {
    private final CafeOrderRepository orderRepository;
    private final OrderWorkflowService workflow;

    public BaristaController(CafeOrderRepository orderRepository, OrderWorkflowService workflow) {
        this.orderRepository = orderRepository;
        this.workflow = workflow;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("orders", orderRepository.findByStatusInOrderByCreatedAtAsc(
                List.of(OrderStatus.PAGADO, OrderStatus.EN_PREPARACION)));
        model.addAttribute("paidCount", orderRepository.countByStatus(OrderStatus.PAGADO));
        model.addAttribute("preparingCount", orderRepository.countByStatus(OrderStatus.EN_PREPARACION));
        return "barista/dashboard";
    }

    @PostMapping("/pedidos/{id}/iniciar")
    public String start(@PathVariable Long id, Authentication authentication, RedirectAttributes redirect) {
        try {
            workflow.startPreparation(id, authentication.getName());
            redirect.addFlashAttribute("success", "Pedido #" + id + " tomado para preparación.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/barista/dashboard";
    }

    @PostMapping("/pedidos/{id}/listo")
    public String ready(@PathVariable Long id, Authentication authentication, RedirectAttributes redirect) {
        try {
            workflow.markReady(id, authentication.getName());
            redirect.addFlashAttribute("success", "Pedido #" + id + " listo. El Mesero ya puede verlo.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/barista/dashboard";
    }
}
