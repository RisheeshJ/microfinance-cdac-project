package com.microfinance.service;

import com.microfinance.model.Installment;
import com.microfinance.model.InstallmentStatus;
import com.microfinance.repository.InstallmentRepository;
import com.microfinance.util.RepaymentRules;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

// There is no timer in this project, so before pages that show loan status we call this method.
// It marks late instalments OVERDUE and updates their penalty up to today.
@Service
public class OverdueService {

    private final InstallmentRepository installmentRepository;

    public OverdueService(InstallmentRepository installmentRepository) {
        this.installmentRepository = installmentRepository;
    }

    @Transactional
    public void refreshOverdue() {
        LocalDate today = LocalDate.now();
        for (Installment i : installmentRepository.findByStatusNotAndDueDateBefore(InstallmentStatus.PAID, today)) {
            RepaymentRules.refresh(i, today);    // changes are saved automatically when the method ends
        }
    }
}
