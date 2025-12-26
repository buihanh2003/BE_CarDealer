package com.example.cardealer.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;

import java.util.Objects;
import java.util.Optional;

public class SecurityUtils {
    public static Optional<String> getCurrentUserLogin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(Objects.nonNull(authentication)) {
            Object object = authentication.getPrincipal();

            if (Objects.nonNull(object) && object instanceof User) {
                return Optional.of(((User) object).getUsername());
            }
        }
        return Optional.empty();
    }
}
