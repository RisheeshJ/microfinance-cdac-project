package com.microfinance.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "installments")
public class Installment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "loan_id", nullable = false)
    private Loan loan;

    @Column(nullable = false)
    private int installmentNumber;

    @Column(nullable = false)
    private LocalDate dueDate;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal principalDue;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal interestDue;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal totalDue;

    // Late-payment penalty. Recalculated by RepaymentRules while the instalment is unpaid.
    @Column(nullable = false, precision = 15, scale = 2,
            columnDefinition = "decimal(15,2) not null default 0")
    private BigDecimal penaltyAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amountPaid = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InstallmentStatus status = InstallmentStatus.PENDING;

    // ---- Calculated helpers (not stored) ----
    public BigDecimal getAmountOwed() { return totalDue.add(penaltyAmount); }

    public BigDecimal getOutstanding() {
        BigDecimal o = getAmountOwed().subtract(amountPaid);
        return o.signum() < 0 ? BigDecimal.ZERO : o;
    }

    public long getDaysOverdue() {
        return Math.max(ChronoUnit.DAYS.between(dueDate, LocalDate.now()), 0);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Loan getLoan() { return loan; }
    public void setLoan(Loan loan) { this.loan = loan; }
    public int getInstallmentNumber() { return installmentNumber; }
    public void setInstallmentNumber(int n) { this.installmentNumber = n; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public BigDecimal getPrincipalDue() { return principalDue; }
    public void setPrincipalDue(BigDecimal v) { this.principalDue = v; }
    public BigDecimal getInterestDue() { return interestDue; }
    public void setInterestDue(BigDecimal v) { this.interestDue = v; }
    public BigDecimal getTotalDue() { return totalDue; }
    public void setTotalDue(BigDecimal v) { this.totalDue = v; }
    public BigDecimal getPenaltyAmount() { return penaltyAmount; }
    public void setPenaltyAmount(BigDecimal v) { this.penaltyAmount = v; }
    public BigDecimal getAmountPaid() { return amountPaid; }
    public void setAmountPaid(BigDecimal v) { this.amountPaid = v; }
    public InstallmentStatus getStatus() { return status; }
    public void setStatus(InstallmentStatus status) { this.status = status; }
}
