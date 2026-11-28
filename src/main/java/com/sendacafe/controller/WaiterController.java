package com.sendacafe.controller;

import com.sendacafe.model.OrderStatus;
import com.sendacafe.repository.CafeOrderRepository;
import com.sendacafe.service.OrderWorkflowService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.core.Authentication;

@Controller
@RequestMapping("/mesero")
public class WaiterController {
    private final CafeOrderRepository orderRepository;
    private final OrderWorkflowService workflow;

    public WaiterController(CafeOrderRepository orderRepository, OrderWorkflowService workflow) {
        this.orderRepository = orderRepository;
        this.workflow = workflow;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("orders", orderRepository.findByStatusOrderByCreatedAtAsc(OrderStatus.LISTO_PARA_ENTREGA));
        model.addAttribute("readyCount", orderRepository.countByStatus(OrderStatus.LISTO_PARA_ENTREGA));
        return "mesero/dashboard";
    }

    @PostMapping("/pedidos/{id}/entregar")
    public String deliver(@PathVariable Long id, Authentication authentication, RedirectAttributes redirect) {
        try {
            workflow.confirmDelivery(id, authentication.getName());
            redirect.addFlashAttribute("success", "Entrega del pedido #" + id + " confirmada.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/mesero/dashboard";
    }
}
