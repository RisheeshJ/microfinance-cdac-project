package com.microfinance.util;

import com.microfinance.model.Payment;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Finds the payments between two dates using BINARY SEARCH.
 * The list must already be sorted by payment date (oldest first).
 * Binary search needs about log2(n) steps instead of looking at all n payments.
 */
public final class PaymentLedger {

    private PaymentLedger() { }

    // index of the FIRST payment whose date is on or after 'target'
    public static int lowerBound(List<Payment> sorted, LocalDate target) {
        int low = 0, high = sorted.size();
        while (low < high) {
            int mid = (low + high) >>> 1;
            if (sorted.get(mid).getPaymentDate().isBefore(target)) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }
        return low;
    }

    // index of the FIRST payment whose date is strictly after 'target'
    public static int upperBound(List<Payment> sorted, LocalDate target) {
        int low = 0, high = sorted.size();
        while (low < high) {
            int mid = (low + high) >>> 1;
            if (sorted.get(mid).getPaymentDate().isAfter(target)) {
                high = mid;
            } else {
                low = mid + 1;
            }
        }
        return low;
    }

    // Payments with from <= date <= to. A null 'from' or 'to' means "no limit".
    public static List<Payment> between(List<Payment> sortedByDate, LocalDate from, LocalDate to) {
        int start = (from == null) ? 0 : lowerBound(sortedByDate, from);
        int end = (to == null) ? sortedByDate.size() : upperBound(sortedByDate, to);
        if (start >= end) {
            return new ArrayList<>();
        }
        return new ArrayList<>(sortedByDate.subList(start, end));
    }
}
