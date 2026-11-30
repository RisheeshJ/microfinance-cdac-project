package com.microfinance.controller;

import com.microfinance.model.Customer;
import com.microfinance.service.CustomerService;
import com.microfinance.service.LoanService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Every address starting with /customers comes here.
@Controller
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final LoanService loanService;

    public CustomerController(CustomerService customerService, LoanService loanService) {
        this.customerService = customerService;
        this.loanService = loanService;
    }

    // GET /customers  or  /customers?keyword=ravi   -> the table of customers
    @GetMapping
    public String list(@RequestParam(required = false) String keyword, Model model) {
        model.addAttribute("customers", customerService.search(keyword));
        model.addAttribute("keyword", keyword);
        return "customers/list";
    }

    // GET /customers/suggest?q=ra  -> JSON list of names starting with "ra" (used by the search box)
    @GetMapping("/suggest")
    @ResponseBody
    public java.util.List<String> suggest(@RequestParam String q) {
        return customerService.suggestNames(q);
    }

    // GET /customers/new  -> empty form
    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("customer", new Customer());
        prepareForm(model, "Add Customer", "/customers");
        return "customers/form";
    }

    // POST /customers  -> the form was submitted
    @PostMapping
    public String create(@ModelAttribute Customer customer, Model model, RedirectAttributes redirect) {
        try {
            Customer saved = customerService.create(customer);
            redirect.addFlashAttribute("success", "Customer \"" + saved.getFullName() + "\" was added.");
            return "redirect:/customers";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            prepareForm(model, "Add Customer", "/customers");
            return "customers/form";   // show the form again, keeping what the user typed
        }
    }

    // GET /customers/5  -> details page
    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        try {
            model.addAttribute("customer", customerService.getById(id));
            model.addAttribute("loans", loanService.findByCustomer(id));
            return "customers/view";
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/customers";
        }
    }

    // GET /customers/5/edit  -> form filled with existing data
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        try {
            model.addAttribute("customer", customerService.getById(id));
            prepareForm(model, "Edit Customer", "/customers/" + id);
            return "customers/form";
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/customers";
        }
    }

    // POST /customers/5  -> edited form submitted
    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute Customer customer,
                         Model model, RedirectAttributes redirect) {
        try {
            Customer saved = customerService.update(id, customer);
            redirect.addFlashAttribute("success", "Customer \"" + saved.getFullName() + "\" was updated.");
            return "redirect:/customers";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            prepareForm(model, "Edit Customer", "/customers/" + id);
            return "customers/form";
        }
    }

    // POST /customers/5/delete
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            customerService.delete(id);
            redirect.addFlashAttribute("success", "Customer was deleted.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/customers";
    }

    private void prepareForm(Model model, String title, String action) {
        model.addAttribute("formTitle", title);
        model.addAttribute("formAction", action);
    }
}
