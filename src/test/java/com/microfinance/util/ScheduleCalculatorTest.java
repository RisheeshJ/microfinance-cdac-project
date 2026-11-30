package com.microfinance.util;

import com.microfinance.model.Installment;
import com.microfinance.model.InterestType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Run this class with the green play button. No database or web server is needed.
class ScheduleCalculatorTest {

    // compares money values by value, ignoring trailing zeros
    private void assertMoney(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual),
                "expected " + expected + " but was " + actual);
    }

    private BigDecimal sumPrincipal(List<Installment> list) {
        return list.stream().map(Installment::getPrincipalDue).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumInterest(List<Installment> list) {
        return list.stream().map(Installment::getInterestDue).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Test
    void flatLoan_12000_at_10percent_for_12_months() {
        List<Installment> s = ScheduleCalculator.generate(new BigDecimal("12000.00"),
                new BigDecimal("10.00"), 12, InterestType.FLAT, LocalDate.of(2026, 1, 1));

        assertEquals(12, s.size());
        assertMoney("1100.00", s.get(0).getTotalDue());     // (12000 + 1200) / 12
        assertMoney("12000.00", sumPrincipal(s));
        assertMoney("1200.00", sumInterest(s));
    }

    @Test
    void flatLoan_rounding_leftover_goes_to_last_installment() {
        // 10000 / 7 does not divide evenly, but the totals must still match exactly
        List<Installment> s = ScheduleCalculator.generate(new BigDecimal("10000.00"),
                new BigDecimal("12.00"), 7, InterestType.FLAT, LocalDate.of(2026, 1, 1));

        assertMoney("1428.57", s.get(0).getPrincipalDue());
        assertMoney("1428.58", s.get(6).getPrincipalDue());  // last one absorbs the extra paisa
        assertMoney("10000.00", sumPrincipal(s));
        assertMoney("700.00", sumInterest(s));
    }

    @Test
    void reducingBalance_100000_at_12percent_for_12_months() {
        List<Installment> s = ScheduleCalculator.generate(new BigDecimal("100000.00"),
                new BigDecimal("12.00"), 12, InterestType.REDUCING_BALANCE, LocalDate.of(2026, 1, 1));

        assertEquals(12, s.size());
        assertMoney("8884.88", s.get(0).getTotalDue());      // the well-known EMI for these terms
        assertMoney("1000.00", s.get(0).getInterestDue());   // 1% of 100000 in month 1
        assertMoney("100000.00", sumPrincipal(s));           // principal fully repaid, balance zero
    }

    @Test
    void reducingBalance_interest_falls_every_month() {
        List<Installment> s = ScheduleCalculator.generate(new BigDecimal("50000.00"),
                new BigDecimal("18.00"), 6, InterestType.REDUCING_BALANCE, LocalDate.of(2026, 1, 1));

        for (int i = 1; i < s.size(); i++) {
            assertEquals(true, s.get(i).getInterestDue().compareTo(s.get(i - 1).getInterestDue()) < 0,
                    "interest should decrease in installment " + (i + 1));
        }
    }

    @Test
    void dueDates_are_one_month_apart_and_handle_month_end() {
        List<Installment> s = ScheduleCalculator.generate(new BigDecimal("10000.00"),
                new BigDecimal("12.00"), 3, InterestType.FLAT, LocalDate.of(2026, 1, 31));

        assertEquals(LocalDate.of(2026, 2, 28), s.get(0).getDueDate());
        assertEquals(LocalDate.of(2026, 3, 31), s.get(1).getDueDate());
        assertEquals(LocalDate.of(2026, 4, 30), s.get(2).getDueDate());
    }
}
