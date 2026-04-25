package com.finance.expense_tracker.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class AppUserPrincipal implements UserDetails {

    private final long userId;
    private final String email;
    private final String passwordHash;
    private final String displayName;
    private final boolean onboardingCompleted;

    public AppUserPrincipal(
            long userId,
            String email,
            String passwordHash,
            String displayName,
            boolean onboardingCompleted
    ) {
        this.userId = userId;
        this.email = email;
        this.passwordHash = passwordHash;
        this.displayName = displayName;
        this.onboardingCompleted = onboardingCompleted;
    }

    public long getUserId() {
        return userId;
    }

    public String getDisplayName() {
        return displayName != null ? displayName : email;
    }

    public boolean isOnboardingCompleted() {
        return onboardingCompleted;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
