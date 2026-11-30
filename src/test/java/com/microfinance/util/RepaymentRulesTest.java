package com.microfinance.util;

import com.microfinance.model.Installment;
import com.microfinance.model.InstallmentStatus;
import com.microfinance.model.InterestType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RepaymentRulesTest {

    private void assertMoney(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), "expected " + expected + " but was " + actual);
    }

    // 12000 at 10% flat for 3 months from 1 Jan 2026 -> three instalments of 4100.00
    // due 1 Feb, 1 Mar and 1 Apr 2026
    private List<Installment> schedule() {
        return ScheduleCalculator.generate(new BigDecimal("12000.00"), new BigDecimal("10.00"),
                3, InterestType.FLAT, LocalDate.of(2026, 1, 1));
    }

    @Test
    void penalty_is_zero_when_not_late() {
        assertMoney("0.00", RepaymentRules.penaltyFor(new BigDecimal("10000.00"),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 1)));
        assertMoney("0.00", RepaymentRules.penaltyFor(new BigDecimal("10000.00"),
                LocalDate.of(2026, 1, 10), LocalDate.of(2026, 1, 1)));
    }

    @Test
    void penalty_is_point_one_percent_per_day() {
        // 10 days late on 10000 -> 10 x 0.1% x 10000 = 100.00
        assertMoney("100.00", RepaymentRules.penaltyFor(new BigDecimal("10000.00"),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 11)));
    }

    @Test
    void penalty_is_capped_at_25_percent() {
        assertMoney("2500.00", RepaymentRules.penaltyFor(new BigDecimal("10000.00"),
                LocalDate.of(2025, 1, 1), LocalDate.of(2026, 1, 1)));
    }

    @Test
    void partial_payment_fills_oldest_instalment_first() {
        List<Installment> s = schedule();
        LocalDate day = LocalDate.of(2026, 2, 1);

        BigDecimal left = RepaymentRules.allocate(s, new BigDecimal("6000.00"), day, day);

        assertMoney("0.00", left);
        assertEquals(InstallmentStatus.PAID, s.get(0).getStatus());
        assertMoney("1900.00", s.get(1).getAmountPaid());
        assertEquals(InstallmentStatus.PARTIAL, s.get(1).getStatus());
        assertEquals(InstallmentStatus.PENDING, s.get(2).getStatus());
    }

    @Test
    void unpaid_instalment_becomes_overdue_and_gets_penalty() {
        List<Installment> s = schedule();
        // customer paid the first EMI on its due date; today is 10 days after the second due date
        RepaymentRules.allocate(s, new BigDecimal("4100.00"), LocalDate.of(2026, 2, 1), LocalDate.of(2026, 3, 11));

        assertEquals(InstallmentStatus.PAID, s.get(0).getStatus());
        assertEquals(InstallmentStatus.OVERDUE, s.get(1).getStatus());
        assertMoney("41.00", s.get(1).getPenaltyAmount());       // 4100 x 0.1% x 10 days
        assertMoney("4141.00", s.get(1).getOutstanding());
        assertEquals(InstallmentStatus.PENDING, s.get(2).getStatus());
    }

    @Test
    void paying_everything_marks_all_paid_and_returns_leftover() {
        List<Installment> s = schedule();
        LocalDate day = LocalDate.of(2026, 2, 1);

        BigDecimal left = RepaymentRules.allocate(s, new BigDecimal("20000.00"), day, day);

        assertMoney("7700.00", left);       // 20000 - 3 x 4100
        for (Installment i : s) {
            assertEquals(InstallmentStatus.PAID, i.getStatus());
        }
    }
}
