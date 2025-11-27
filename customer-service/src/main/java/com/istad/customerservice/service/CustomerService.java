package com.istad.customerservice.service;

import com.istad.customerservice.dto.CustomerResponse;
import org.springframework.stereotype.Service;


public interface CustomerService {

    CustomerResponse getAllCustomers();

}
