package com.microfinance.service;

import com.microfinance.dto.BarRow;
import com.microfinance.dto.DashboardStats;
import com.microfinance.dto.OverdueRow;
import com.microfinance.model.Installment;
import com.microfinance.model.InstallmentStatus;
import com.microfinance.model.Loan;
import com.microfinance.model.LoanStatus;
import com.microfinance.model.Payment;
import com.microfinance.repository.CustomerRepository;
import com.microfinance.repository.InstallmentRepository;
import com.microfinance.repository.LoanRepository;
import com.microfinance.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Stream;

// Builds every number on the dashboard.
// DATA STRUCTURES USED HERE:  HashMap (group by loan), PriorityQueue (top overdue), TreeMap (months in order)
@Service
public class DashboardService {

    private static final int TOP_N = 5;
    private static final int MONTHS_SHOWN = 6;

    private final CustomerRepository customerRepository;
    private final LoanRepository loanRepository;
    private final PaymentRepository paymentRepository;
    private final InstallmentRepository installmentRepository;
    private final OverdueService overdueService;

    public DashboardService(CustomerRepository customerRepository, LoanRepository loanRepository,
                            PaymentRepository paymentRepository, InstallmentRepository installmentRepository,
                            OverdueService overdueService) {
        this.customerRepository = customerRepository;
        this.loanRepository = loanRepository;
        this.paymentRepository = paymentRepository;
        this.installmentRepository = installmentRepository;
        this.overdueService = overdueService;
    }

    public DashboardStats build() {
        overdueService.refreshOverdue();
        LocalDate today = LocalDate.now();
        DashboardStats stats = new DashboardStats();

        // ---- simple totals ----
        stats.setTotalCustomers(customerRepository.count());
        stats.setActiveLoans(loanRepository.countByStatus(LoanStatus.ACTIVE));
        stats.setClosedLoans(loanRepository.countByStatus(LoanStatus.CLOSED));
        stats.setTotalDisbursed(sum(loanRepository.findAll().stream().map(Loan::getPrincipal)));

        List<Payment> payments = paymentRepository.findAll();
        stats.setTotalCollected(sum(payments.stream().map(Payment::getAmount)));
        stats.setTotalOutstanding(sum(installmentRepository.findByStatusNot(InstallmentStatus.PAID)
                .stream().map(Installment::getOutstanding)));

        // ---- overdue: HashMap groups the overdue instalments by loan ----
        List<Installment> overdue = installmentRepository.findByStatus(InstallmentStatus.OVERDUE);
        Map<Long, OverdueRow> byLoan = new HashMap<>();
        for (Installment i : overdue) {
            Loan loan = i.getLoan();
            OverdueRow row = byLoan.computeIfAbsent(loan.getId(), id ->
                    new OverdueRow(loan.getId(), loan.getCustomer().getId(), loan.getCustomer().getFullName()));
            row.add(i.getOutstanding(), ChronoUnit.DAYS.between(i.getDueDate(), today));
        }
        stats.setOverdueInstallments(overdue.size());
        stats.setOverdueLoans(byLoan.size());
        stats.setOverdueAmount(sum(overdue.stream().map(Installment::getOutstanding)));

        // ---- PriorityQueue (a heap) always gives the loan with the LARGEST overdue amount first ----
        PriorityQueue<OverdueRow> heap = new PriorityQueue<>(
                Comparator.comparing(OverdueRow::getOverdueAmount).reversed());
        heap.addAll(byLoan.values());
        List<OverdueRow> top = new ArrayList<>();
        for (int k = 0; k < TOP_N && !heap.isEmpty(); k++) {
            top.add(heap.poll());
        }
        stats.setTopOverdue(top);

        // ---- TreeMap keeps the months sorted, so we can drop the oldest ones easily ----
        TreeMap<YearMonth, BigDecimal> byMonth = new TreeMap<>();
        for (Payment p : payments) {
            byMonth.merge(YearMonth.from(p.getPaymentDate()), p.getAmount(), BigDecimal::add);
        }
        while (byMonth.size() > MONTHS_SHOWN) {
            byMonth.pollFirstEntry();
        }
        BigDecimal max = byMonth.values().stream().max(Comparator.naturalOrder()).orElse(BigDecimal.ONE);
        DateTimeFormatter label = DateTimeFormatter.ofPattern("MMM yyyy");
        List<BarRow> bars = new ArrayList<>();
        for (Map.Entry<YearMonth, BigDecimal> e : byMonth.entrySet()) {
            int percent = e.getValue().multiply(BigDecimal.valueOf(100)).divide(max, 0, RoundingMode.HALF_UP).intValue();
            bars.add(new BarRow(e.getKey().format(label), e.getValue(), percent));
        }
        stats.setMonthlyCollections(bars);

        return stats;
    }

    private BigDecimal sum(Stream<BigDecimal> values) {
        return values.reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
