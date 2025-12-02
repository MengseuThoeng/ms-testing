package com.istad.apigateway.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    @GetMapping("/test")
    public Map<String, Object> test() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Gateway is working!");
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }

    @GetMapping("/me")
    public Map<String, Object> auth(@AuthenticationPrincipal OidcUser oidcUser) {

        System.out.println("\n========================================");
        System.out.println("📞 /api/v1/auth/me endpoint called!");
        System.out.println("========================================");

        if (oidcUser == null) {
            System.out.println("❌ ERROR: oidcUser is NULL - User not authenticated!");
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Not authenticated");
            error.put("message", "Please login first");
            return error;
        }

        System.out.println("✅ User IS authenticated!");
        System.out.println("=== USER INFO ===");
        System.out.println("User ID: " + oidcUser.getSubject());
        System.out.println("Username: " + oidcUser.getPreferredUsername());
        System.out.println("Email: " + oidcUser.getEmail());
        System.out.println("First Name: " + oidcUser.getGivenName());
        System.out.println("Last Name: " + oidcUser.getFamilyName());

        // Get profile_id from claims
        String profileId = oidcUser.getClaimAsString("profile_id");
        System.out.println("Profile ID: " + profileId);

        Map<String, Object> response = new HashMap<>();
        response.put("userId", oidcUser.getSubject());
        response.put("username", oidcUser.getPreferredUsername());
        response.put("email", oidcUser.getEmail());
        response.put("firstName", oidcUser.getGivenName());
        response.put("lastName", oidcUser.getFamilyName());

        System.out.println("📤 Sending response: " + response);
        System.out.println("========================================\n");

        return response;
    }
}
