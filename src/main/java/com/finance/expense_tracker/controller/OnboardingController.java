package com.finance.expense_tracker.controller;

import com.finance.expense_tracker.model.AppUser;
import com.finance.expense_tracker.repository.AppUserRepository;
import com.finance.expense_tracker.repository.UserProfileRepository;
import com.finance.expense_tracker.security.AppUserPrincipal;
import com.finance.expense_tracker.security.CurrentUserService;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class OnboardingController {

    private final CurrentUserService currentUserService;
    private final AppUserRepository appUserRepository;
    private final UserProfileRepository userProfileRepository;

    public OnboardingController(
            CurrentUserService currentUserService,
            AppUserRepository appUserRepository,
            UserProfileRepository userProfileRepository
    ) {
        this.currentUserService = currentUserService;
        this.appUserRepository = appUserRepository;
        this.userProfileRepository = userProfileRepository;
    }

    @GetMapping("/onboarding")
    public String onboarding(Model model) {
        AppUserPrincipal p = currentUserService.requirePrincipal();
        if (p.isOnboardingCompleted()) {
            return "redirect:/dashboard";
        }
        long uid = p.getUserId();
        double salary = 60_000d;
        String city = "";
        int familySize = 1;
        var profile = userProfileRepository.findById(uid);
        if (profile.isPresent()) {
            var up = profile.get();
            salary = up.getSalary();
            city = up.getCity() != null ? up.getCity() : "";
            familySize = Math.max(1, up.getFamilySize());
        }
        model.addAttribute("salary", salary);
        model.addAttribute("city", city);
        model.addAttribute("familySize", familySize);
        model.addAttribute("displayName", p.getDisplayName());
        model.addAttribute("pageTitle", "Welcome — set up your space");
        model.addAttribute("activeNav", "onboarding");
        return "onboarding";
    }

    @PostMapping("/onboarding/complete")
    public String complete(
            @RequestParam double salary,
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "1") int familySize,
            @RequestParam(required = false) String displayName
    ) {
        AppUserPrincipal p = currentUserService.requirePrincipal();
        long uid = p.getUserId();
        if (userProfileRepository.findById(uid).isPresent()) {
            userProfileRepository.update(uid, salary, city != null ? city : "", Math.max(1, familySize));
        } else {
            userProfileRepository.insert(uid, salary, city != null ? city : "", Math.max(1, familySize));
        }
        if (displayName != null && !displayName.isBlank()) {
            appUserRepository.updateDisplayName(uid, displayName.trim());
        }
        appUserRepository.updateOnboardingCompleted(uid, true);
        refreshPrincipal(uid);
        return "redirect:/dashboard";
    }

    private void refreshPrincipal(long userId) {
        AppUser u = appUserRepository.findById(userId).orElseThrow();
        AppUserPrincipal fresh = new AppUserPrincipal(
                u.getId(),
                u.getEmail(),
                u.getPasswordHash(),
                u.getDisplayName(),
                true
        );
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                fresh,
                null,
                fresh.getAuthorities()
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
    }
}
