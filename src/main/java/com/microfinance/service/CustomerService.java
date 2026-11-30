package com.microfinance.service;

import com.microfinance.model.Customer;
import com.microfinance.repository.CustomerRepository;
import com.microfinance.util.Trie;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

// The Service holds the BUSINESS RULES (what is allowed and what is not).
// Controller -> Service -> Repository -> Database
@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private volatile Trie nameTrie;      // cached prefix tree of customer names (null = must be rebuilt)

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    // Returns all customers (newest first), or only those matching the search word.
    public List<Customer> search(String keyword) {
        Sort newestFirst = Sort.by(Sort.Direction.DESC, "id");
        if (keyword == null || keyword.isBlank()) {
            return customerRepository.findAll(newestFirst);
        }
        String k = keyword.trim();
        return customerRepository.findByFullNameContainingIgnoreCaseOrPhoneContaining(k, k, newestFirst);
    }

    public Customer getById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found (id " + id + ")."));
    }

    @Transactional
    public Customer create(Customer form) {
        form.setId(null);
        clean(form);
        checkDuplicates(form, null);
        nameTrie = null;
        return customerRepository.save(form);
    }

    @Transactional
    public Customer update(Long id, Customer form) {
        Customer existing = getById(id);
        clean(form);
        checkDuplicates(form, id);

        existing.setFullName(form.getFullName());
        existing.setPhone(form.getPhone());
        existing.setEmail(form.getEmail());
        existing.setAddress(form.getAddress());
        existing.setIdNumber(form.getIdNumber());
        existing.setDateOfBirth(form.getDateOfBirth());
        nameTrie = null;
        return customerRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Customer customer = getById(id);
        if (!customer.getLoans().isEmpty()) {
            throw new IllegalStateException(
                    "Cannot delete " + customer.getFullName() + ": this customer has loan records.");
        }
        nameTrie = null;
        customerRepository.delete(customer);
    }

    // Autocomplete: up to 8 customer names that start with what the user typed (uses the Trie).
    public List<String> suggestNames(String prefix) {
        if (prefix == null || prefix.isBlank()) {
            return new java.util.ArrayList<>();
        }
        Trie trie = nameTrie;
        if (trie == null) {              // build the tree only when something changed
            trie = new Trie();
            for (Customer c : customerRepository.findAll()) {
                String name = c.getFullName();
                trie.insert(name, name);                       // search by full name
                for (String word : name.split("\\s+")) {
                    trie.insert(word, name);                   // and by each single word (first / last name)
                }
            }
            nameTrie = trie;
        }
        return trie.suggest(prefix.trim(), 8);
    }

    // ---------- private helper methods ----------

    // Trims spaces, turns empty text into null, and validates the fields.
    private void clean(Customer c) {
        c.setFullName(blankToNull(c.getFullName()));
        c.setPhone(blankToNull(c.getPhone()));
        c.setEmail(blankToNull(c.getEmail()));
        c.setAddress(blankToNull(c.getAddress()));
        c.setIdNumber(blankToNull(c.getIdNumber()));   // must be null (not "") because it is UNIQUE

        if (c.getFullName() == null) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (c.getPhone() == null) {
            throw new IllegalArgumentException("Phone number is required.");
        }
        if (!c.getPhone().matches("\\d{10}")) {
            throw new IllegalArgumentException("Phone number must be exactly 10 digits.");
        }
        if (c.getDateOfBirth() != null) {
            if (c.getDateOfBirth().isAfter(LocalDate.now())) {
                throw new IllegalArgumentException("Date of birth cannot be in the future.");
            }
            if (c.getDateOfBirth().isAfter(LocalDate.now().minusYears(18))) {
                throw new IllegalArgumentException("Customer must be at least 18 years old.");
            }
        }
    }

    // selfId = the customer being edited (null when adding a new one),
    // so a customer is not reported as a duplicate of himself.
    private void checkDuplicates(Customer c, Long selfId) {
        customerRepository.findByPhone(c.getPhone()).ifPresent(other -> {
            if (!other.getId().equals(selfId)) {
                throw new IllegalArgumentException("A customer with this phone number already exists.");
            }
        });
        if (c.getIdNumber() != null) {
            customerRepository.findByIdNumber(c.getIdNumber()).ifPresent(other -> {
                if (!other.getId().equals(selfId)) {
                    throw new IllegalArgumentException("A customer with this ID number already exists.");
                }
            });
        }
    }

    private String blankToNull(String s) {
        if (s == null || s.isBlank()) return null;
        return s.trim();
    }
}
