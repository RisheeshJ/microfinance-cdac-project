package com.microfinance.dto;

import com.microfinance.model.Payment;
import com.microfinance.model.PaymentMode;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

// Result of the "collections between two dates" report.
public class CollectionReport {

    private final List<Payment> payments;
    private final BigDecimal total;
    private final Map<PaymentMode, BigDecimal> byMode;

    public CollectionReport(List<Payment> payments, BigDecimal total, Map<PaymentMode, BigDecimal> byMode) {
        this.payments = payments;
        this.total = total;
        this.byMode = byMode;
    }

    public List<Payment> getPayments() { return payments; }
    public BigDecimal getTotal() { return total; }
    public Map<PaymentMode, BigDecimal> getByMode() { return byMode; }
    public int getCount() { return payments.size(); }
}
