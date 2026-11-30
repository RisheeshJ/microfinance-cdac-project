package com.microfinance.util;

import com.microfinance.model.Payment;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaymentLedgerTest {

    private Payment on(int day) {
        Payment p = new Payment();
        p.setPaymentDate(LocalDate.of(2026, 1, day));
        return p;
    }

    // sorted by date: 1, 5, 5, 10, 20 January
    private List<Payment> ledger() {
        List<Payment> list = new ArrayList<>();
        for (int d : new int[]{1, 5, 5, 10, 20}) list.add(on(d));
        return list;
    }

    @Test
    void finds_payments_inside_the_range_including_both_ends() {
        List<Payment> r = PaymentLedger.between(ledger(), LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10));
        assertEquals(3, r.size());     // 5, 5, 10
    }

    @Test
    void no_limit_returns_everything() {
        assertEquals(5, PaymentLedger.between(ledger(), null, null).size());
        assertEquals(3, PaymentLedger.between(ledger(), null, LocalDate.of(2026, 1, 9)).size());   // 1, 5, 5
        assertEquals(2, PaymentLedger.between(ledger(), LocalDate.of(2026, 1, 6), null).size());   // 10, 20
    }

    @Test
    void range_with_no_payments_gives_empty_list() {
        assertEquals(0, PaymentLedger.between(ledger(), LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 28)).size());
        assertEquals(0, PaymentLedger.between(ledger(), LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31)).size());
        assertEquals(0, PaymentLedger.between(new ArrayList<>(), LocalDate.of(2026, 1, 1), null).size());
    }
}
