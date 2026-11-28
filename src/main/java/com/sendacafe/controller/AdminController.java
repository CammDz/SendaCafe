package com.sendacafe.controller;

import com.sendacafe.dto.ProductForm;
import com.sendacafe.model.AppUser;
import com.sendacafe.model.CafeProduct;
import com.sendacafe.model.OrderStatus;
import com.sendacafe.model.PreparationArea;
import com.sendacafe.repository.AppUserRepository;
import com.sendacafe.repository.CafeOrderRepository;
import com.sendacafe.repository.ProductRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.core.Authentication;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final ProductRepository productRepository;
    private final AppUserRepository userRepository;
    private final CafeOrderRepository orderRepository;
    private final com.sendacafe.service.AccountService accountService;

    public AdminController(ProductRepository productRepository,
                           AppUserRepository userRepository,
                           CafeOrderRepository orderRepository,
                           com.sendacafe.service.AccountService accountService) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.accountService = accountService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("activeProducts", productRepository.countByActiveTrue());
        model.addAttribute("totalUsers", userRepository.count());
        model.addAttribute("totalOrders", orderRepository.count());
        model.addAttribute("unpaidOrders", orderRepository.countByStatus(OrderStatus.RECIBIDO_SIN_PAGAR));
        model.addAttribute("inPreparation", orderRepository.countByStatus(OrderStatus.EN_PREPARACION));
        model.addAttribute("readyOrders", orderRepository.countByStatus(OrderStatus.LISTO_PARA_ENTREGA));
        model.addAttribute("cancelledOrders", orderRepository.countByStatus(OrderStatus.CANCELADO));
        return "admin/dashboard";
    }

    @GetMapping("/products")
    public String products(Model model) {
        model.addAttribute("products", productRepository.findAllByOrderByNameAsc());
        return "admin/products";
    }

    @GetMapping("/products/new")
    public String newProduct(Model model) {
        model.addAttribute("form", new ProductForm());
        model.addAttribute("preparationAreas", PreparationArea.values());
        model.addAttribute("pageTitle", "Nuevo producto");
        return "admin/product-form";
    }

    @GetMapping("/products/{id}/edit")
    public String editProduct(@PathVariable Long id, Model model) {
        CafeProduct product = productRepository.findById(id).orElseThrow();
        ProductForm form = new ProductForm();
        form.setId(product.getId());
        form.setName(product.getName());
        form.setDescription(product.getDescription());
        form.setPrice(product.getPrice());
        form.setPreparationArea(product.getPreparationArea());
        model.addAttribute("form", form);
        model.addAttribute("preparationAreas", PreparationArea.values());
        model.addAttribute("pageTitle", "Editar producto");
        return "admin/product-form";
    }

    @PostMapping("/products/save")
    public String saveProduct(@Valid @ModelAttribute("form") ProductForm form,
                              BindingResult result,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("preparationAreas", PreparationArea.values());
            model.addAttribute("pageTitle", form.getId() == null ? "Nuevo producto" : "Editar producto");
            return "admin/product-form";
        }

        if (form.getId() == null) {
            productRepository.save(new CafeProduct(form.getName().trim(), form.getDescription(), form.getPrice(), true, form.getPreparationArea()));
            redirectAttributes.addFlashAttribute("success", "Producto creado correctamente.");
        } else {
            CafeProduct product = productRepository.findById(form.getId()).orElseThrow();
            product.update(form.getName().trim(), form.getDescription(), form.getPrice(), form.getPreparationArea());
            productRepository.save(product);
            redirectAttributes.addFlashAttribute("success", "Producto actualizado correctamente.");
        }
        return "redirect:/admin/products";
    }

    @PostMapping("/products/{id}/toggle")
    public String toggleProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        CafeProduct product = productRepository.findById(id).orElseThrow();
        product.toggleActive();
        productRepository.save(product);
        redirectAttributes.addFlashAttribute("success",
                product.isActive() ? "Producto activado." : "Producto desactivado.");
        return "redirect:/admin/products";
    }

    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userRepository.findAllByOrderByFullNameAsc());
        return "admin/users";
    }

    @PostMapping("/users/{id}/toggle")
    public String toggleUser(@PathVariable Long id,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        AppUser user = userRepository.findById(id).orElseThrow();
        if (user.getUsername().equals(authentication.getName())) {
            redirectAttributes.addFlashAttribute("error", "No puedes desactivar tu propia cuenta.");
            return "redirect:/admin/users";
        }
        user.setActive(!user.isActive());
        userRepository.save(user);
        redirectAttributes.addFlashAttribute("success",
                user.isActive() ? "Cuenta activada." : "Cuenta desactivada.");
        return "redirect:/admin/users";
    }

    @GetMapping("/pedidos")
    public String orders(Model model) {
        model.addAttribute("orders", orderRepository.findAllByOrderByCreatedAtDesc());
        return "admin/orders";
    }
    @GetMapping("/users/new")
    public String newStaffUser(Model model) {
        model.addAttribute("staffRoles", java.util.List.of(
                com.sendacafe.model.Role.CAJERO,
                com.sendacafe.model.Role.BARISTA,
                com.sendacafe.model.Role.MESERO));
        return "admin/user-form";
    }

    @PostMapping("/users/create")
    public String createStaffUser(@RequestParam String fullName,
                                  @RequestParam String username,
                                  @RequestParam String password,
                                  @RequestParam String confirmPassword,
                                  @RequestParam com.sendacafe.model.Role role,
                                  RedirectAttributes redirect) {
        try {
            accountService.createStaff(fullName, username, password, confirmPassword, role);
            redirect.addFlashAttribute("success", "Cuenta de " + role + " creada correctamente.");
            return "redirect:/admin/users";
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            redirect.addFlashAttribute("fullName", fullName);
            redirect.addFlashAttribute("username", username);
            return "redirect:/admin/users/new";
        }
    }

    @GetMapping("/reportes")
    public String reports(Model model) {
        java.util.List<com.sendacafe.model.CafeOrder> all = orderRepository.findAllByOrderByCreatedAtDesc();
        java.util.List<com.sendacafe.dto.OrderAuditRow> rows = new java.util.ArrayList<>();
        java.util.List<Long> preparationSeconds = new java.util.ArrayList<>();
        for (com.sendacafe.model.CafeOrder order : all) {
            String duration = "—";
            if (order.getPreparationStartedAt() != null && order.getReadyAt() != null) {
                long seconds = Math.max(0, java.time.Duration.between(
                        order.getPreparationStartedAt(), order.getReadyAt()).getSeconds());
                preparationSeconds.add(seconds);
                duration = (seconds / 60) + " min " + (seconds % 60) + " s";
            }
            rows.add(new com.sendacafe.dto.OrderAuditRow(order, duration));
        }
        double averageMinutes = preparationSeconds.stream().mapToLong(Long::longValue).average().orElse(0) / 60.0;
        model.addAttribute("auditRows", rows);
        model.addAttribute("averagePreparationMinutes", String.format(java.util.Locale.US, "%.1f", averageMinutes));
        model.addAttribute("completedPreparations", preparationSeconds.size());
        model.addAttribute("cancelledOrders", orderRepository.countByStatus(OrderStatus.CANCELADO));
        model.addAttribute("deliveredOrders", orderRepository.countByStatus(OrderStatus.ENTREGADO));
        return "admin/reports";
    }

    @GetMapping("/codigo-qr")
    public String qrCode() { return "admin/qr-code"; }

}
