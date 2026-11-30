package com.microfinance.controller;

import com.microfinance.service.DemoDataService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class DemoDataController {

    private final DemoDataService demoDataService;

    public DemoDataController(DemoDataService demoDataService) {
        this.demoDataService = demoDataService;
    }

    @PostMapping("/demo/load")
    public String load(RedirectAttributes redirect) {
        try {
            redirect.addFlashAttribute("success", demoDataService.load());
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("error", "Could not load demo data: " + e.getMessage());
        }
        return "redirect:/";
    }
}
