package com.gateway.api.graphql;

import java.util.UUID;

import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;

import com.gateway.api.entity.User;
import com.gateway.api.repository.UserRepository;

@Controller 
public class UserQueryResolver {
    private final UserRepository userRepository;

    public UserQueryResolver(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @QueryMapping 
    public User me() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof UUID userId)) {
            throw new IllegalStateException("User is not authenticated");
        }

        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalStateException("Authenticated user not found"));
    }
}
