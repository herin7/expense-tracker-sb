package com.finance.expense_tracker.bootstrap;

import com.finance.expense_tracker.repository.AppUserRepository;
import com.finance.expense_tracker.repository.UserProfileRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds a demo account when the database has no users (local / first run).
 */
@Component
@Order(50)
@Profile("!test")
public class DemoAccountsBootstrap implements ApplicationRunner {

    public static final String DEMO_EMAIL = "demo@local.dev";
    public static final String DEMO_PASSWORD = "demo123";

    private final AppUserRepository appUserRepository;
    private final UserProfileRepository userProfileRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoAccountsBootstrap(
            AppUserRepository appUserRepository,
            UserProfileRepository userProfileRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.appUserRepository = appUserRepository;
        this.userProfileRepository = userProfileRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (appUserRepository.count() > 0) {
            return;
        }
        long id = appUserRepository.insert(
                DEMO_EMAIL,
                passwordEncoder.encode(DEMO_PASSWORD),
                "Demo crew",
                true
        );
        if (userProfileRepository.findById(id).isEmpty()) {
            userProfileRepository.insert(id, 120_000d, "Mumbai", 3);
        }
    }
}
