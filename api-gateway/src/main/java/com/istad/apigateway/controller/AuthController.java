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

    @GetMapping("/me")
    public Map<String, Object> auth(@AuthenticationPrincipal OidcUser oidcUser) {

        System.out.println("=== USER INFO ===");
        System.out.println("User ID: " + oidcUser.getSubject());
        System.out.println("Username: " + oidcUser.getPreferredUsername());
        System.out.println("Email: " + oidcUser.getEmail());
        System.out.println("Name: " + oidcUser.getFullName());

        // Get profile_id from claims
        String profileId = oidcUser.getClaimAsString("profile_id");
        System.out.println("Profile ID: " + profileId);

        System.out.println("\n=== ALL CLAIMS ===");
        oidcUser.getClaims().forEach((key, value) -> {
            System.out.println(key + " = " + value);
        });

        Map<String, Object> response = new HashMap<>();
        response.put("userId", oidcUser.getSubject());
        response.put("username", oidcUser.getPreferredUsername());
        response.put("email", oidcUser.getEmail());
        response.put("name", oidcUser.getFullName());
        response.put("firstName", oidcUser.getGivenName());
        response.put("lastName", oidcUser.getFamilyName());
        response.put("profile_id", profileId);
        response.put("emailVerified", oidcUser.getEmailVerified());
        response.put("allClaims", oidcUser.getClaims());

        return response;
    }
}
