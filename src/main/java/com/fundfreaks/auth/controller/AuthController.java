package com.fundfreaks.auth.controller;

import com.fundfreaks.auth.model.User;
import com.fundfreaks.auth.service.UserService;
import com.fundfreaks.auth.config.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> req) {
        User user = userService.register(
                req.get("username"),
                req.get("password"),
                req.get("role")
        );

        return ResponseEntity.ok(
                Collections.singletonMap("message", "User registered successfully")
        );
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> req) {
        return userService.findByUsername(req.get("username"))
                .filter(user -> passwordEncoder.matches(req.get("password"), user.getPassword()))
                .map(user -> ResponseEntity.ok(
                        Collections.singletonMap("token",
                                jwtService.generateToken(user.getUsername(), user.getRole()))
                ))
                .orElse(ResponseEntity.status(401)
                        .body(Collections.singletonMap("error", "Invalid credentials")));
    }
}
