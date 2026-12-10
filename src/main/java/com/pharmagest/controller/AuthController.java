package com.pharmagest.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @GetMapping("/me")
    public Map<String, Object> me(Authentication authentication) {
        Map<String, Object> infos = new LinkedHashMap<>();
        infos.put("username", authentication.getName());
        infos.put("roles", authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).toList());
        return infos;
    }
}
