package com.microfinance.service;

import com.microfinance.dto.LoanForm;
import com.microfinance.model.Customer;
import com.microfinance.model.Installment;
import com.microfinance.model.Loan;
import com.microfinance.model.LoanStatus;
import com.microfinance.repository.CustomerRepository;
import com.microfinance.repository.LoanRepository;
import com.microfinance.util.ScheduleCalculator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class LoanService {

    // Business limits. Change these numbers if your project document says otherwise.
    private static final BigDecimal MIN_PRINCIPAL = new BigDecimal("1000");
    private static final BigDecimal MAX_PRINCIPAL = new BigDecimal("10000000");
    private static final BigDecimal MAX_RATE = new BigDecimal("60");
    private static final int MIN_TERM = 1;
    private static final int MAX_TERM = 120;

    private final LoanRepository loanRepository;
    private final CustomerRepository customerRepository;
    private final OverdueService overdueService;

    public LoanService(LoanRepository loanRepository, CustomerRepository customerRepository,
                       OverdueService overdueService) {
        this.loanRepository = loanRepository;
        this.customerRepository = customerRepository;
        this.overdueService = overdueService;
    }

    public List<Loan> findAll() {
        return loanRepository.findAllByOrderByIdDesc();
    }

    public List<Loan> findByCustomer(Long customerId) {
        return loanRepository.findByCustomerIdOrderByIdDesc(customerId);
    }

    public Loan getWithDetails(Long id) {
        overdueService.refreshOverdue();     // mark late instalments and update penalties first
        return loanRepository.findWithDetailsById(id)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found (id " + id + ")."));
    }

    // Creates the loan AND its whole repayment schedule in one go.
    // @Transactional = either everything is saved, or nothing is.
    @Transactional
    public Loan createLoan(LoanForm form) {
        validate(form);

        Customer customer = customerRepository.findById(form.getCustomerId())
                .orElseThrow(() -> new IllegalArgumentException("Selected customer does not exist."));

        BigDecimal principal = form.getPrincipal().setScale(2, RoundingMode.HALF_UP);
        BigDecimal rate = form.getAnnualInterestRate().setScale(2, RoundingMode.HALF_UP);

        Loan loan = new Loan();
        loan.setCustomer(customer);
        loan.setPrincipal(principal);
        loan.setAnnualInterestRate(rate);
        loan.setTermMonths(form.getTermMonths());
        loan.setInterestType(form.getInterestType());
        loan.setDisbursementDate(form.getDisbursementDate());
        loan.setStatus(LoanStatus.ACTIVE);

        // the EMI engine builds the schedule; we attach every row to the loan
        List<Installment> schedule = ScheduleCalculator.generate(
                principal, rate, form.getTermMonths(), form.getInterestType(), form.getDisbursementDate());
        schedule.forEach(loan::addInstallment);

        return loanRepository.save(loan);   // cascade = ALL, so the installments are saved too
    }

    private void validate(LoanForm f) {
        if (f.getCustomerId() == null) {
            throw new IllegalArgumentException("Please select a customer.");
        }
        if (f.getPrincipal() == null
                || f.getPrincipal().compareTo(MIN_PRINCIPAL) < 0
                || f.getPrincipal().compareTo(MAX_PRINCIPAL) > 0) {
            throw new IllegalArgumentException("Loan amount must be between Rs. 1,000 and Rs. 1,00,00,000.");
        }
        if (f.getAnnualInterestRate() == null
                || f.getAnnualInterestRate().signum() <= 0
                || f.getAnnualInterestRate().compareTo(MAX_RATE) > 0) {
            throw new IllegalArgumentException("Interest rate must be above 0 and at most 60% per year.");
        }
        if (f.getTermMonths() == null || f.getTermMonths() < MIN_TERM || f.getTermMonths() > MAX_TERM) {
            throw new IllegalArgumentException("Term must be between 1 and 120 months.");
        }
        if (f.getInterestType() == null) {
            throw new IllegalArgumentException("Please choose an interest type.");
        }
        if (f.getDisbursementDate() == null) {
            throw new IllegalArgumentException("Please choose the disbursement date.");
        }
    }
}
