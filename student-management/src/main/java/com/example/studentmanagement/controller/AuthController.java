package com.example.studentmanagement.controller;

import com.example.studentmanagement.model.AppUser;
import com.example.studentmanagement.repository.AppUserRepository;
import com.example.studentmanagement.security.PasswordHasher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    public static final String SESSION_USER_ID = "userId";

    private final AppUserRepository users;

    public AuthController(AppUserRepository users) {
        this.users = users;
    }

    public record LoginRequest(
            @NotBlank(message = "Email is required")
            @Email(message = "Enter a valid email address")
            String email,
            @NotBlank(message = "Password is required")
            String password
    ) {}

    public record RegisterRequest(
            @NotBlank(message = "Full name is required")
            @Size(min = 2, max = 80, message = "Enter a name between 2 and 80 characters")
            String fullName,
            @NotBlank(message = "Email is required")
            @Email(message = "Enter a valid email address")
            String email,
            @NotBlank(message = "Password is required")
            @Size(min = 6, max = 128, message = "Password must be at least 6 characters")
            String password
    ) {}

    @PostMapping("/login")
    public Map<String, Object> login(@Valid @RequestBody LoginRequest body, HttpServletRequest request) {
        String email = body.email().trim().toLowerCase();
        AppUser user = users.findByEmailIgnoreCase(email)
                .filter(u -> PasswordHasher.matches(body.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        startSession(request, user);
        return toUserDto(user);
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody RegisterRequest body, HttpServletRequest request) {
        String email = body.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists");
        }
        AppUser user = users.save(new AppUser(
                body.fullName().trim(),
                email,
                PasswordHasher.hash(body.password()),
                "USER"
        ));
        startSession(request, user);
        return ResponseEntity.status(HttpStatus.CREATED).body(toUserDto(user));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public Map<String, Object> me(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute(SESSION_USER_ID) == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please sign in to continue");
        }
        Long id = (Long) session.getAttribute(SESSION_USER_ID);
        AppUser user = users.findById(id)
                .orElseThrow(() -> {
                    session.invalidate();
                    return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please sign in to continue");
                });
        return toUserDto(user);
    }

    private void startSession(HttpServletRequest request, AppUser user) {
        HttpSession session = request.getSession(true);
        request.changeSessionId();
        session.setAttribute(SESSION_USER_ID, user.getId());
    }

    private Map<String, Object> toUserDto(AppUser u) {
        return Map.of(
                "id", u.getId(),
                "fullName", u.getFullName(),
                "email", u.getEmail(),
                "role", u.getRole()
        );
    }
}

