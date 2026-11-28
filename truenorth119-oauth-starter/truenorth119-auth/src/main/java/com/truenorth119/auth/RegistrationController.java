package com.truenorth119.auth;

import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class RegistrationController {
    private final JdbcTemplate jdbc;
    private final PasswordEncoder encoder;

    public RegistrationController(JdbcTemplate jdbc, PasswordEncoder encoder) {
        this.jdbc = jdbc;
        this.encoder = encoder;
    }

    @GetMapping("/register")
    public String form(Model model) {
        model.addAttribute("registration", new RegistrationForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registration") RegistrationForm registration,
                           BindingResult errors) {
        if (registration.getPassword() != null && registration.getConfirmPassword() != null
                && !registration.getPassword().equals(registration.getConfirmPassword())) {
            errors.rejectValue("confirmPassword", "passwords.mismatch", "Passwords do not match");
        }
        if (registration.getPassword() != null &&
                registration.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            errors.rejectValue("password", "password.tooLong", "Password exceeds 72 UTF-8 bytes");
        }
        if (errors.hasErrors()) return "register";

        String email = registration.getEmail().strip().toLowerCase(Locale.ROOT);
        try {
            // JdbcTemplate uses parameterized statements; never save plaintext passwords.
            jdbc.update("INSERT INTO auth_accounts " +
                    "(subject_id, username, email, password_hash, enabled) " +
                    "VALUES (?, ?, ?, ?, TRUE)",
                UUID.randomUUID().toString(),
                registration.getUsername(),
                email,
                encoder.encode(registration.getPassword()));
        } catch (DuplicateKeyException duplicate) {
            errors.reject("duplicate", "That username or email is unavailable.");
            return "register";
        }
        return "registration-success";
    }
}
