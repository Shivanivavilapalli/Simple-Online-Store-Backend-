package com.example.onlinestore.service;

import com.example.onlinestore.dto.CustomerRequest;
import com.example.onlinestore.dto.CustomerResponse;
import com.example.onlinestore.entity.Customer;
import com.example.onlinestore.exception.CustomerNotFoundException;
import com.example.onlinestore.exception.EmailAlreadyExistsException;
import com.example.onlinestore.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public CustomerResponse createCustomer(CustomerRequest request) {
        if (customerRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException("Customer with email " + request.email() + " already exists");
        }

        Customer customer = new Customer();
        customer.setName(request.name());
        customer.setEmail(request.email());

        Customer saved = customerRepository.save(customer);
        return CustomerResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll().stream()
            .map(CustomerResponse::fromEntity)
            .toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
            .orElseThrow(() -> new CustomerNotFoundException("Customer with ID " + id + " not found"));
        return CustomerResponse.fromEntity(customer);
    }
}
