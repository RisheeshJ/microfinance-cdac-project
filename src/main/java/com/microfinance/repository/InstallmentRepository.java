package com.microfinance.repository;

import com.microfinance.model.Installment;
import com.microfinance.model.InstallmentStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface InstallmentRepository extends JpaRepository<Installment, Long> {

    // unpaid instalments whose due date has already passed (candidates for OVERDUE)
    List<Installment> findByStatusNotAndDueDateBefore(InstallmentStatus status, LocalDate date);

    List<Installment> findByStatusNot(InstallmentStatus status);

    // with loan and customer loaded, for the reports
    @EntityGraph(attributePaths = {"loan", "loan.customer"})
    List<Installment> findByStatus(InstallmentStatus status);
}
