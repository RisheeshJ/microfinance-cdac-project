package com.microfinance.controller;

import com.microfinance.dto.LoanForm;
import com.microfinance.dto.PaymentForm;
import com.microfinance.model.InterestType;
import com.microfinance.model.Loan;
import com.microfinance.model.PaymentMode;
import com.microfinance.service.CustomerService;
import com.microfinance.service.LoanService;
import com.microfinance.service.PaymentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/loans")
public class LoanController {

    private final LoanService loanService;
    private final CustomerService customerService;
    private final PaymentService paymentService;

    public LoanController(LoanService loanService, CustomerService customerService,
                          PaymentService paymentService) {
        this.loanService = loanService;
        this.customerService = customerService;
        this.paymentService = paymentService;
    }

    // GET /loans  -> table of all loans
    @GetMapping
    public String list(Model model) {
        model.addAttribute("loans", loanService.findAll());
        return "loans/list";
    }

    // GET /loans/new  or  /loans/new?customerId=3  -> empty form (customer pre-selected if given)
    @GetMapping("/new")
    public String newForm(@RequestParam(required = false) Long customerId, Model model) {
        LoanForm form = new LoanForm();
        form.setCustomerId(customerId);
        model.addAttribute("loanForm", form);
        prepareForm(model);
        return "loans/form";
    }

    // POST /loans  -> form submitted
    @PostMapping
    public String create(@ModelAttribute("loanForm") LoanForm form, Model model, RedirectAttributes redirect) {
        try {
            Loan loan = loanService.createLoan(form);
            redirect.addFlashAttribute("success", "Loan created and repayment schedule generated.");
            return "redirect:/loans/" + loan.getId();
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            prepareForm(model);
            return "loans/form";
        }
    }

    // GET /loans/7  -> loan details + repayment schedule
    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        try {
            model.addAttribute("loan", loanService.getWithDetails(id));
            model.addAttribute("payments", paymentService.findByLoan(id));
            model.addAttribute("paymentForm", new PaymentForm());
            model.addAttribute("paymentModes", PaymentMode.values());
            return "loans/view";
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/loans";
        }
    }

    private void prepareForm(Model model) {
        model.addAttribute("customers", customerService.search(null));
        model.addAttribute("interestTypes", InterestType.values());
    }
}
