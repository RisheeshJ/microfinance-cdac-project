package com.microfinance.controller;

import com.microfinance.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
@RequestMapping("/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/overdue")
    public String overdue(Model model) {
        model.addAttribute("items", reportService.overdueReport());
        return "reports/overdue";
    }

    // /reports/collections?from=2026-11-01&to=2026-11-30   (both optional)
    @GetMapping("/collections")
    public String collections(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                              Model model) {
        model.addAttribute("report", reportService.collections(from, to));
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        return "reports/collections";
    }
}
