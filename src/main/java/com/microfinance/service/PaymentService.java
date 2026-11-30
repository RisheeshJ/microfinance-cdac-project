package com.microfinance.service;

import com.microfinance.dto.PaymentForm;
import com.microfinance.model.InstallmentStatus;
import com.microfinance.model.Loan;
import com.microfinance.model.LoanStatus;
import com.microfinance.model.Payment;
import com.microfinance.repository.LoanRepository;
import com.microfinance.repository.PaymentRepository;
import com.microfinance.util.RepaymentRules;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final LoanRepository loanRepository;

    public PaymentService(PaymentRepository paymentRepository, LoanRepository loanRepository) {
        this.paymentRepository = paymentRepository;
        this.loanRepository = loanRepository;
    }

    public List<Payment> findByLoan(Long loanId) {
        return paymentRepository.findByLoanIdOrderByPaymentDateDescIdDesc(loanId);
    }

    // Records a payment, spreads it over the oldest unpaid instalments and closes the loan when fully paid.
    @Transactional
    public Payment recordPayment(Long loanId, PaymentForm form) {
        LocalDate today = LocalDate.now();

        if (form.getAmount() == null || form.getAmount().signum() <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero.");
        }
        if (form.getPaymentDate() == null) {
            throw new IllegalArgumentException("Please choose the payment date.");
        }
        if (form.getPaymentDate().isAfter(today)) {
            throw new IllegalArgumentException("Payment date cannot be in the future.");
        }
        if (form.getMode() == null) {
            throw new IllegalArgumentException("Please choose the payment mode.");
        }

        Loan loan = loanRepository.findWithDetailsById(loanId)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found (id " + loanId + ")."));

        if (loan.getStatus() == LoanStatus.CLOSED) {
            throw new IllegalArgumentException("This loan is already fully repaid.");
        }
        if (form.getPaymentDate().isBefore(loan.getDisbursementDate())) {
            throw new IllegalArgumentException("Payment date cannot be before the loan was disbursed.");
        }

        BigDecimal amount = form.getAmount().setScale(2, RoundingMode.HALF_UP);

        // work out what is owed on the payment date (with penalties up to that date)
        loan.getInstallments().forEach(i -> RepaymentRules.refresh(i, form.getPaymentDate()));
        BigDecimal outstanding = loan.getTotalOutstanding();
        if (amount.compareTo(outstanding) > 0) {
            throw new IllegalArgumentException(
                    "Amount is more than the outstanding balance of Rs. " + outstanding.toPlainString() + ".");
        }

        RepaymentRules.allocate(loan.getInstallments(), amount, form.getPaymentDate(), today);

        Payment payment = new Payment();
        payment.setLoan(loan);
        payment.setAmount(amount);
        payment.setPaymentDate(form.getPaymentDate());
        payment.setMode(form.getMode());
        payment.setRemarks(form.getRemarks() == null || form.getRemarks().isBlank() ? null : form.getRemarks().trim());
        paymentRepository.save(payment);

        boolean allPaid = loan.getInstallments().stream().allMatch(i -> i.getStatus() == InstallmentStatus.PAID);
        if (allPaid) {
            loan.setStatus(LoanStatus.CLOSED);
        }
        loanRepository.save(loan);
        return payment;
    }
}
