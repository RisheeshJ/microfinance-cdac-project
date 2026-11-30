package com.microfinance.dto;

import com.microfinance.model.InterestType;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

// Holds ONLY what the user types into the "New Loan" form.
// (A DTO = Data Transfer Object. It keeps form data separate from the database entity.)
public class LoanForm {

    private Long customerId;
    private BigDecimal principal;
    private BigDecimal annualInterestRate;
    private Integer termMonths;
    private InterestType interestType = InterestType.REDUCING_BALANCE;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate disbursementDate = LocalDate.now();

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public BigDecimal getPrincipal() { return principal; }
    public void setPrincipal(BigDecimal principal) { this.principal = principal; }
    public BigDecimal getAnnualInterestRate() { return annualInterestRate; }
    public void setAnnualInterestRate(BigDecimal r) { this.annualInterestRate = r; }
    public Integer getTermMonths() { return termMonths; }
    public void setTermMonths(Integer termMonths) { this.termMonths = termMonths; }
    public InterestType getInterestType() { return interestType; }
    public void setInterestType(InterestType interestType) { this.interestType = interestType; }
    public LocalDate getDisbursementDate() { return disbursementDate; }
    public void setDisbursementDate(LocalDate d) { this.disbursementDate = d; }
}
