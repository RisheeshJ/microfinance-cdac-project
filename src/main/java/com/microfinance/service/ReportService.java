package com.microfinance.service;

import com.microfinance.dto.CollectionReport;
import com.microfinance.model.Installment;
import com.microfinance.model.InstallmentStatus;
import com.microfinance.model.Payment;
import com.microfinance.model.PaymentMode;
import com.microfinance.repository.InstallmentRepository;
import com.microfinance.repository.PaymentRepository;
import com.microfinance.util.PaymentLedger;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
public class ReportService {

    private final InstallmentRepository installmentRepository;
    private final PaymentRepository paymentRepository;
    private final OverdueService overdueService;

    public ReportService(InstallmentRepository installmentRepository, PaymentRepository paymentRepository,
                         OverdueService overdueService) {
        this.installmentRepository = installmentRepository;
        this.paymentRepository = paymentRepository;
        this.overdueService = overdueService;
    }

    // Every overdue instalment, the oldest (most days late) first.
    public List<Installment> overdueReport() {
        overdueService.refreshOverdue();
        List<Installment> list = new ArrayList<>(installmentRepository.findByStatus(InstallmentStatus.OVERDUE));
        list.sort(Comparator.comparing(Installment::getDueDate).thenComparing(Installment::getId));
        return list;
    }

    // Payments received between two dates (either may be null = no limit).
    public CollectionReport collections(LocalDate from, LocalDate to) {
        List<Payment> ledger = paymentRepository.findAllByOrderByPaymentDateAscIdAsc();
        List<Payment> inRange = PaymentLedger.between(ledger, from, to);      // binary search

        BigDecimal total = BigDecimal.ZERO;
        Map<PaymentMode, BigDecimal> byMode = new EnumMap<>(PaymentMode.class);
        for (Payment p : inRange) {
            total = total.add(p.getAmount());
            byMode.merge(p.getMode(), p.getAmount(), BigDecimal::add);
        }
        Collections.reverse(inRange);          // show the newest payment first
        return new CollectionReport(inRange, total, byMode);
    }
}
