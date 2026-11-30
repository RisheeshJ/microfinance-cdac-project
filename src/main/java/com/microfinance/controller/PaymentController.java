package com.microfinance.controller;

import com.microfinance.dto.PaymentForm;
import com.microfinance.model.Payment;
import com.microfinance.service.PaymentService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // POST /loans/7/payments  -> the "Record Payment" form on the loan page
    @PostMapping("/loans/{loanId}/payments")
    public String pay(@PathVariable Long loanId, @ModelAttribute PaymentForm form, RedirectAttributes redirect) {
        try {
            Payment p = paymentService.recordPayment(loanId, form);
            redirect.addFlashAttribute("success", "Payment of Rs. " + p.getAmount() + " recorded.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/loans/" + loanId;
    }
}
