package com.retrace.backend.controller;

import com.retrace.backend.dto.AuthRequest;
import com.retrace.backend.model.AuthToken;
import com.retrace.backend.model.User;
import com.retrace.backend.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;

    // POST /api/auth/register
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody AuthRequest request) {
        User user = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Akun berhasil dibuat", "username", user.getUsername()));
    }

    // POST /api/auth/login
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        AuthToken token = authService.login(request);
        User user = authService.authenticate("Bearer " + token.getToken());
        return ResponseEntity.ok(Map.of(
                "token", token.getToken(),
                "username", user.getUsername(),
                "expiresAt", token.getExpiresAt().toString()));
    }

    // GET /api/auth/me  (cek token masih valid)
    @GetMapping("/me")
    public ResponseEntity<?> me(@RequestHeader(value = "Authorization", required = false) String authorization) {
        User user = authService.authenticate(authorization);
        return ResponseEntity.ok(Map.of("id", user.getId().toString(), "username", user.getUsername()));
    }
}
