package com.microfinance.util;

import com.microfinance.model.Installment;
import com.microfinance.model.InstallmentStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * The rules for late penalties and for spreading a payment over instalments.
 * Pure Java, so it can be unit-tested without a database.
 *
 * PENALTY RULE: 0.1% of the instalment amount for every day it is late, capped at 25% of that amount.
 */
public final class RepaymentRules {

    public static final BigDecimal DAILY_PENALTY_RATE = new BigDecimal("0.001");   // 0.1% per day
    public static final BigDecimal PENALTY_CAP = new BigDecimal("0.25");           // never more than 25%

    private RepaymentRules() { }

    // Penalty for one instalment if it is still unpaid on date 'asOf'.
    public static BigDecimal penaltyFor(BigDecimal totalDue, LocalDate dueDate, LocalDate asOf) {
        long daysLate = ChronoUnit.DAYS.between(dueDate, asOf);
        if (daysLate <= 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        BigDecimal penalty = totalDue.multiply(DAILY_PENALTY_RATE).multiply(BigDecimal.valueOf(daysLate));
        BigDecimal cap = totalDue.multiply(PENALTY_CAP);
        if (penalty.compareTo(cap) > 0) {
            penalty = cap;
        }
        return penalty.setScale(2, RoundingMode.HALF_UP);
    }

    // What status should this instalment have on date 'asOf'?
    public static InstallmentStatus statusOf(Installment i, LocalDate asOf) {
        if (i.getOutstanding().signum() == 0) return InstallmentStatus.PAID;
        if (i.getDueDate().isBefore(asOf)) return InstallmentStatus.OVERDUE;
        if (i.getAmountPaid().signum() > 0) return InstallmentStatus.PARTIAL;
        return InstallmentStatus.PENDING;
    }

    // Brings penalty and status of an UNPAID instalment up to date. Paid instalments are frozen.
    public static void refresh(Installment i, LocalDate asOf) {
        if (i.getStatus() == InstallmentStatus.PAID) return;
        i.setPenaltyAmount(penaltyFor(i.getTotalDue(), i.getDueDate(), asOf));
        i.setStatus(statusOf(i, asOf));
    }

    /**
     * Spreads a payment over the instalments, OLDEST FIRST (the list must be in instalment order).
     * A payment may be partial: it fills instalment 1, then 2, and so on until the money runs out.
     *
     * @param paymentDate the date the customer paid (penalties are counted up to this date)
     * @param today       today's date (used to set the final statuses)
     * @return money left over (0 if the payment fitted in the unpaid balance)
     */
    public static BigDecimal allocate(List<Installment> installments, BigDecimal amount,
                                      LocalDate paymentDate, LocalDate today) {
        for (Installment i : installments) {
            refresh(i, paymentDate);
        }

        BigDecimal remaining = amount;
        for (Installment i : installments) {
            if (remaining.signum() <= 0) break;
            if (i.getStatus() == InstallmentStatus.PAID) continue;

            BigDecimal pay = remaining.min(i.getOutstanding());
            i.setAmountPaid(i.getAmountPaid().add(pay));
            remaining = remaining.subtract(pay);
            if (i.getOutstanding().signum() == 0) {
                i.setStatus(InstallmentStatus.PAID);
            }
        }

        for (Installment i : installments) {
            refresh(i, today);       // instalments that are still unpaid may be overdue today
        }
        return remaining;
    }
}
