package com.finance.expense_tracker.service;

import com.finance.expense_tracker.repository.AppUserRepository;
import com.finance.expense_tracker.repository.UserProfileRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserRegistrationService {

    private final AppUserRepository appUserRepository;
    private final UserProfileRepository userProfileRepository;
    private final PasswordEncoder passwordEncoder;

    public UserRegistrationService(
            AppUserRepository appUserRepository,
            UserProfileRepository userProfileRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.appUserRepository = appUserRepository;
        this.userProfileRepository = userProfileRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void register(String email, String rawPassword, String displayName) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email required");
        }
        if (rawPassword == null || rawPassword.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }
        if (appUserRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("That email is already registered");
        }
        String trimmedEmail = email.trim();
        int at = trimmedEmail.indexOf('@');
        String derived = at > 0 ? trimmedEmail.substring(0, Math.min(at, 40)) : trimmedEmail.substring(0, Math.min(trimmedEmail.length(), 40));
        String name = displayName != null && !displayName.isBlank() ? displayName.trim() : derived;
        long id = appUserRepository.insert(
                email.trim(),
                passwordEncoder.encode(rawPassword),
                name,
                false
        );
        if (userProfileRepository.findById(id).isEmpty()) {
            userProfileRepository.insert(id, 60_000d, "", 1);
        }
    }
}
