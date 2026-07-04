package com.jram.auth_service.security;

import com.jram.auth_service.entity.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SecurityContextService {

    public UserDetails getCurrentUserDetails() {
        Authentication authentication = getAuthentication();
        if (authentication == null || isAnonymous(authentication)) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof UserDetails userDetails) {
            return userDetails;
        }
        return null;
    }

    public User getCurrentUser() {
        UserDetails userDetails = getCurrentUserDetails();
        if (userDetails instanceof User user) {
            return user;
        }
        return null;
    }

    public Collection<? extends GrantedAuthority> getCurrentAuthorities() {
        Authentication authentication = getAuthentication();
        if (authentication == null || isAnonymous(authentication)) {
            return Collections.emptyList();
        }
        return authentication.getAuthorities();
    }

    public Set<String> getCurrentRoles() {
        return getCurrentAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
    }

    public boolean isAuthenticated() {
        Authentication authentication = getAuthentication();
        return authentication != null && !isAnonymous(authentication) && authentication.isAuthenticated();
    }

    private Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    private boolean isAnonymous(Authentication authentication) {
        return authentication instanceof AnonymousAuthenticationToken;
    }
}
