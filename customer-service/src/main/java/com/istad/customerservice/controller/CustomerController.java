package com.istad.customerservice.controller;

import com.istad.customerservice.domain.Customer;
import com.istad.customerservice.dto.CustomerResponse;
import com.istad.customerservice.service.CustomerService;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/customer")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping("/public")
    public CustomerResponse getCustomerPublic() {
        return   customerService.getAllCustomers();
    }

    @GetMapping("/private")
    public CustomerResponse getCustomerPrivate() {
        return customerService.getAllCustomers();
    }


    @GetMapping("/me")
    public Map<String, Object> auth(JwtAuthenticationToken authentication) {

        // Get all claims from JWT token
        Map<String, Object> claims = authentication.getTokenAttributes();

        // Extract profile_id
        String profileId = (String) claims.get("profile_id");

        return Map.of(
                "username", claims.get("preferred_username"),
                "email", claims.get("email"),
                "name", claims.get("name"),
                "profile_id", profileId != null ? profileId : "N/A",
                "userId", claims.get("sub"),
                "allClaims", claims  // For debugging
        );
    }


}
