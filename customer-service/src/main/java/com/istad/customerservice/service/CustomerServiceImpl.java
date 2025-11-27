package com.istad.customerservice.service;

import com.istad.customerservice.dto.CustomerResponse;
import com.istad.customerservice.service.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService{

    private final CustomerRepository customerRepository;

    @Override
    public CustomerResponse getAllCustomers() {
        return CustomerResponse.builder()
                .customerNumber("CUS-001")
                .firstName("John")
                .lastName("Doe")
                .build();
    }
}

