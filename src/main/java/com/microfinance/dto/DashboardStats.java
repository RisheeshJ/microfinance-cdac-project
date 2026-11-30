package com.microfinance.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// All the numbers shown on the dashboard, packed in one object.
public class DashboardStats {

    private long totalCustomers;
    private long activeLoans;
    private long closedLoans;
    private BigDecimal totalDisbursed = BigDecimal.ZERO;
    private BigDecimal totalCollected = BigDecimal.ZERO;
    private BigDecimal totalOutstanding = BigDecimal.ZERO;
    private int overdueInstallments;
    private int overdueLoans;
    private BigDecimal overdueAmount = BigDecimal.ZERO;
    private List<OverdueRow> topOverdue = new ArrayList<>();
    private List<BarRow> monthlyCollections = new ArrayList<>();

    public long getTotalCustomers() { return totalCustomers; }
    public void setTotalCustomers(long v) { this.totalCustomers = v; }
    public long getActiveLoans() { return activeLoans; }
    public void setActiveLoans(long v) { this.activeLoans = v; }
    public long getClosedLoans() { return closedLoans; }
    public void setClosedLoans(long v) { this.closedLoans = v; }
    public BigDecimal getTotalDisbursed() { return totalDisbursed; }
    public void setTotalDisbursed(BigDecimal v) { this.totalDisbursed = v; }
    public BigDecimal getTotalCollected() { return totalCollected; }
    public void setTotalCollected(BigDecimal v) { this.totalCollected = v; }
    public BigDecimal getTotalOutstanding() { return totalOutstanding; }
    public void setTotalOutstanding(BigDecimal v) { this.totalOutstanding = v; }
    public int getOverdueInstallments() { return overdueInstallments; }
    public void setOverdueInstallments(int v) { this.overdueInstallments = v; }
    public int getOverdueLoans() { return overdueLoans; }
    public void setOverdueLoans(int v) { this.overdueLoans = v; }
    public BigDecimal getOverdueAmount() { return overdueAmount; }
    public void setOverdueAmount(BigDecimal v) { this.overdueAmount = v; }
    public List<OverdueRow> getTopOverdue() { return topOverdue; }
    public void setTopOverdue(List<OverdueRow> v) { this.topOverdue = v; }
    public List<BarRow> getMonthlyCollections() { return monthlyCollections; }
    public void setMonthlyCollections(List<BarRow> v) { this.monthlyCollections = v; }
}
