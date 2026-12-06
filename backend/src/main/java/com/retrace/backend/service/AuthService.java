package com.retrace.backend.service;

import com.retrace.backend.dto.AuthRequest;
import com.retrace.backend.exception.ApiException;
import com.retrace.backend.model.AuthToken;
import com.retrace.backend.model.User;
import com.retrace.backend.repository.AuthTokenRepository;
import com.retrace.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class AuthService {
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_]{3,20}$");
    private static final Duration TOKEN_TTL = Duration.ofDays(7);

    private final SecureRandom random = new SecureRandom();

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthTokenRepository tokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public User register(AuthRequest request) {
        String username = request == null || request.username() == null ? "" : request.username().trim();
        String password = request == null || request.password() == null ? "" : request.password();

        if (!USERNAME.matcher(username).matches()) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Username 3-20 karakter, hanya huruf, angka, dan underscore");
        }
        if (password.length() < 6 || password.length() > 72) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Password harus 6-72 karakter");
        }
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new ApiException(HttpStatus.CONFLICT, "Username sudah dipakai");
        }
        return userRepository.save(new User(username, passwordEncoder.encode(password)));
    }

    /** Mengembalikan token baru bila username + password benar. */
    public AuthToken login(AuthRequest request) {
        String username = request == null || request.username() == null ? "" : request.username().trim();
        String password = request == null || request.password() == null ? "" : request.password();

        Optional<User> found = userRepository.findByUsernameIgnoreCase(username);
        if (found.isEmpty() || !passwordEncoder.matches(password, found.get().getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Username atau password salah");
        }
        AuthToken token = new AuthToken(newTokenString(), found.get().getId(), Instant.now().plus(TOKEN_TTL));
        return tokenRepository.save(token);
    }

    /** Membaca header "Authorization: Bearer <token>" lalu mengembalikan user-nya. */
    public User authenticate(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Harus login (header Authorization: Bearer <token>)");
        }
        String tokenValue = authorizationHeader.substring(7).trim();
        AuthToken token = tokenRepository.findById(tokenValue)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Token tidak valid"));
        if (token.getExpiresAt().isBefore(Instant.now())) {
            tokenRepository.delete(token);
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Token kedaluwarsa, silakan login lagi");
        }
        return userRepository.findById(token.getUserId())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User tidak ditemukan"));
    }

    private String newTokenString() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
