package com.microfinance.repository;

import com.microfinance.model.Customer;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

// A Repository talks to the database for us.
// JpaRepository already gives us save(), findAll(), findById(), delete(), count() ... for free.
// Spring also builds the extra methods below just from their NAMES. No SQL needed.
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // SQL: WHERE phone = ?
    Optional<Customer> findByPhone(String phone);

    // SQL: WHERE id_number = ?
    Optional<Customer> findByIdNumber(String idNumber);

    // SQL: WHERE LOWER(full_name) LIKE %?% OR phone LIKE %?%
    List<Customer> findByFullNameContainingIgnoreCaseOrPhoneContaining(String name, String phone, Sort sort);
}
