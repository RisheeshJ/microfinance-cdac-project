package com.microfinance.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "loans")
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal principal;

    // Annual rate in percent, e.g. 12.50
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal annualInterestRate;

    @Column(nullable = false)
    private int termMonths;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InterestType interestType;

    @Column(nullable = false)
    private LocalDate disbursementDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LoanStatus status = LoanStatus.ACTIVE;

    @OneToMany(mappedBy = "loan", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("installmentNumber ASC")
    private List<Installment> installments = new ArrayList<>();

    @OneToMany(mappedBy = "loan")
    @OrderBy("paymentDate ASC")
    private List<Payment> payments = new ArrayList<>();

    public void addInstallment(Installment i) {
        installments.add(i);
        i.setLoan(this);
    }

    // ---- Summary helpers (calculated from the repayment schedule, not stored in the database) ----
    public BigDecimal getTotalPayable() {
        return installments.stream().map(Installment::getTotalDue).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotalInterest() {
        return installments.stream().map(Installment::getInterestDue).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // The regular monthly instalment (the first one; the last may differ by a few paise due to rounding)
    public BigDecimal getMonthlyEmi() {
        return installments.isEmpty() ? BigDecimal.ZERO : installments.get(0).getTotalDue();
    }

    public BigDecimal getTotalPaid() {
        return installments.stream().map(Installment::getAmountPaid).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotalPenalty() {
        return installments.stream().map(Installment::getPenaltyAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotalOutstanding() {
        return installments.stream().map(Installment::getOutstanding).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public BigDecimal getPrincipal() { return principal; }
    public void setPrincipal(BigDecimal principal) { this.principal = principal; }
    public BigDecimal getAnnualInterestRate() { return annualInterestRate; }
    public void setAnnualInterestRate(BigDecimal r) { this.annualInterestRate = r; }
    public int getTermMonths() { return termMonths; }
    public void setTermMonths(int termMonths) { this.termMonths = termMonths; }
    public InterestType getInterestType() { return interestType; }
    public void setInterestType(InterestType interestType) { this.interestType = interestType; }
    public LocalDate getDisbursementDate() { return disbursementDate; }
    public void setDisbursementDate(LocalDate d) { this.disbursementDate = d; }
    public LoanStatus getStatus() { return status; }
    public void setStatus(LoanStatus status) { this.status = status; }
    public List<Installment> getInstallments() { return installments; }
    public void setInstallments(List<Installment> installments) { this.installments = installments; }
    public List<Payment> getPayments() { return payments; }
    public void setPayments(List<Payment> payments) { this.payments = payments; }
}
