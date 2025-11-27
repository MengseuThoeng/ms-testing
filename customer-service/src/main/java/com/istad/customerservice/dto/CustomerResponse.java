package com.istad.customerservice.dto;

import lombok.Builder;

@Builder
public record CustomerResponse(
        String customerNumber,
        String firstName,
        String lastName
) {
}
