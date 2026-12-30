package com.org.naac.service;

import com.org.naac.repository.UsersRepository;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {
    private final UsersRepository usersRepository;

    public CurrentUserService(UsersRepository usersRepository) {
        this.usersRepository = usersRepository;
    }

    public String currentEnrollId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new IllegalStateException("An authenticated user is required for audit tracking");
        }
        return usersRepository.findByUsername(authentication.getName())
                .map(account -> account.enrollId())
                .filter(enrollId -> enrollId != null && !enrollId.isBlank())
                .orElseThrow(() -> new IllegalStateException("Authenticated user has no enrollment ID"));
    }
}