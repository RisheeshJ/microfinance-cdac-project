package com.microfinance.repository;

import com.microfinance.model.Payment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByLoanIdOrderByPaymentDateDescIdDesc(Long loanId);

    // the whole ledger sorted by date (oldest first), with loan and customer loaded
    @EntityGraph(attributePaths = {"loan", "loan.customer"})
    List<Payment> findAllByOrderByPaymentDateAscIdAsc();
}
