package com.microfinance.service;

import com.microfinance.dto.LoanForm;
import com.microfinance.dto.PaymentForm;
import com.microfinance.model.*;
import com.microfinance.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Loads sample customers, loans and payments so the dashboard has something to show.
// Triggered by the "Load demo data" button on the dashboard.
@Service
public class DemoDataService {

    private static final String[][] PEOPLE = {
            {"Rahul Sharma", "9876500001", "DEMO-ID-0001", "Lajpat Nagar, Delhi", "rahul.demo@example.com"},
            {"Priya Verma", "9876500002", "DEMO-ID-0002", "Sector 21, Noida", "priya.demo@example.com"},
            {"Amit Singh", "9876500003", "DEMO-ID-0003", "Karol Bagh, Delhi", "amit.demo@example.com"},
            {"Sunita Devi", "9876500004", "DEMO-ID-0004", "Indirapuram, Ghaziabad", "sunita.demo@example.com"},
            {"Mohit Gupta", "9876500005", "DEMO-ID-0005", "Rohini, Delhi", "mohit.demo@example.com"}
    };

    private final CustomerRepository customerRepository;
    private final CustomerService customerService;
    private final LoanService loanService;
    private final PaymentService paymentService;

    public DemoDataService(CustomerRepository customerRepository, CustomerService customerService,
                           LoanService loanService, PaymentService paymentService) {
        this.customerRepository = customerRepository;
        this.customerService = customerService;
        this.loanService = loanService;
        this.paymentService = paymentService;
    }

    public String load() {
        if (customerRepository.findByPhone(PEOPLE[0][1]).isPresent()) {
            return "Demo data is already loaded.";
        }
        LocalDate today = LocalDate.now();

        List<Customer> customers = new ArrayList<>();
        int year = 1982;
        for (String[] p : PEOPLE) {
            Customer c = new Customer();
            c.setFullName(p[0]);
            c.setPhone(p[1]);
            c.setIdNumber(p[2]);
            c.setAddress(p[3]);
            c.setEmail(p[4]);
            c.setDateOfBirth(LocalDate.of(year++, 6, 15));
            customers.add(customerService.create(c));
        }

        // customer, amount, rate, months, type, disbursed (months ago), instalments paid on time
        makeLoan(customers.get(0), "50000", "12", 12, InterestType.REDUCING_BALANCE, 4, 2);  // 2 overdue
        makeLoan(customers.get(1), "120000", "18", 18, InterestType.REDUCING_BALANCE, 6, 4); // 2 overdue
        makeLoan(customers.get(2), "30000", "10", 6, InterestType.FLAT, 8, 6);               // fully repaid
        Long partialLoan = makeLoan(customers.get(3), "80000", "15", 10, InterestType.FLAT, 3, 0);
        makeLoan(customers.get(4), "200000", "14", 24, InterestType.REDUCING_BALANCE, 1, 1); // current

        // Sunita pays only half of her first EMI (partial payment, then overdue)
        Loan l = loanService.getWithDetails(partialLoan);
        Installment first = l.getInstallments().get(0);
        pay(partialLoan, first.getDueDate(), first.getTotalDue().divide(BigDecimal.valueOf(2), 2, java.math.RoundingMode.HALF_UP),
                "Half payment");

        return "Demo data loaded: 5 customers, 5 loans and their payments.";
    }

    private Long makeLoan(Customer c, String amount, String rate, int months, InterestType type,
                          int monthsAgo, int paidOnTime) {
        LocalDate today = LocalDate.now();

        LoanForm f = new LoanForm();
        f.setCustomerId(c.getId());
        f.setPrincipal(new BigDecimal(amount));
        f.setAnnualInterestRate(new BigDecimal(rate));
        f.setTermMonths(months);
        f.setInterestType(type);
        f.setDisbursementDate(today.minusMonths(monthsAgo));
        Loan loan = loanService.createLoan(f);

        Loan full = loanService.getWithDetails(loan.getId());
        int paid = 0;
        for (Installment i : full.getInstallments()) {
            if (paid >= paidOnTime || i.getDueDate().isAfter(today)) break;
            pay(full.getId(), i.getDueDate(), i.getTotalDue(), "Instalment " + i.getInstallmentNumber());
            paid++;
        }
        return full.getId();
    }

    private void pay(Long loanId, LocalDate date, BigDecimal amount, String remarks) {
        PaymentForm f = new PaymentForm();
        f.setAmount(amount);
        f.setPaymentDate(date);
        f.setMode(date.getDayOfMonth() % 2 == 0 ? PaymentMode.UPI : PaymentMode.CASH);
        f.setRemarks(remarks);
        paymentService.recordPayment(loanId, f);
    }
}
