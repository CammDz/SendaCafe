package com.sendacafe.controller;

import com.sendacafe.repository.ProductRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LandingController {
    private final ProductRepository productRepository;

    public LandingController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @GetMapping({"/", "/landing"})
    public String landing(Model model) {
        var products = productRepository.findByActiveTrueOrderByNameAsc();
        model.addAttribute("featuredProducts", products.stream().limit(4).toList());
        return "landing";
    }
}
