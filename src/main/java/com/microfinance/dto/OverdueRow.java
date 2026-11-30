package com.microfinance.dto;

import java.math.BigDecimal;

// One line of "overdue summary per loan" (all overdue instalments of a loan added together).
public class OverdueRow {

    private final Long loanId;
    private final Long customerId;
    private final String customerName;
    private int overdueInstallments = 0;
    private BigDecimal overdueAmount = BigDecimal.ZERO;
    private long maxDaysLate = 0;

    public OverdueRow(Long loanId, Long customerId, String customerName) {
        this.loanId = loanId;
        this.customerId = customerId;
        this.customerName = customerName;
    }

    public void add(BigDecimal amount, long daysLate) {
        overdueInstallments++;
        overdueAmount = overdueAmount.add(amount);
        maxDaysLate = Math.max(maxDaysLate, daysLate);
    }

    public Long getLoanId() { return loanId; }
    public Long getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public int getOverdueInstallments() { return overdueInstallments; }
    public BigDecimal getOverdueAmount() { return overdueAmount; }
    public long getMaxDaysLate() { return maxDaysLate; }
}
