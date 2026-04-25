package com.finance.expense_tracker.security;

import org.springframework.stereotype.Service;

/**
 * Single-user mode: always returns the fixed user (id=1).
 * No login or SecurityContext is required.
 */
@Service
public class CurrentUserService {

    /** The single application user — always id=1. */
    private static final long SINGLE_USER_ID = 1L;
    private static final AppUserPrincipal SINGLE_USER_PRINCIPAL =
            new AppUserPrincipal(SINGLE_USER_ID, "admin@local", "{noop}unused", "Me", true);

    public long getUserIdOrThrow() {
        return SINGLE_USER_ID;
    }

    public AppUserPrincipal requirePrincipal() {
        return SINGLE_USER_PRINCIPAL;
    }
}

