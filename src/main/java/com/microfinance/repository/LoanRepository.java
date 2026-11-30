package com.microfinance.repository;

import com.microfinance.model.Loan;
import com.microfinance.model.LoanStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    // @EntityGraph = "also load the customer in the same query", so the page can show the name.
    @EntityGraph(attributePaths = "customer")
    List<Loan> findAllByOrderByIdDesc();

    List<Loan> findByCustomerIdOrderByIdDesc(Long customerId);

    long countByStatus(LoanStatus status);

    // Loads the loan together with its customer AND its whole repayment schedule.
    @EntityGraph(attributePaths = {"customer", "installments"})
    Optional<Loan> findWithDetailsById(Long id);
}
