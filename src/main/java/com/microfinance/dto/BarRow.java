package com.microfinance.dto;

import java.math.BigDecimal;

// One bar of the "collections per month" chart on the dashboard.
public class BarRow {

    private final String label;
    private final BigDecimal amount;
    private final int percent;     // bar width, 0-100

    public BarRow(String label, BigDecimal amount, int percent) {
        this.label = label;
        this.amount = amount;
        this.percent = percent;
    }

    public String getLabel() { return label; }
    public BigDecimal getAmount() { return amount; }
    public int getPercent() { return percent; }
}
