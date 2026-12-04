
package com.gateway.api.graphql;

import com.gateway.api.entity.User;
import com.gateway.api.repository.UserRepository;
import com.gateway.api.service.TeamService;

import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Controller
public class TeamMembersUsageResolver {

    private final TeamService teamService;
    private final UserRepository userRepository;

    public TeamMembersUsageResolver(
            TeamService teamService,
            UserRepository userRepository
    ) {
        this.teamService = teamService;
        this.userRepository = userRepository;
    }

    @QueryMapping
    public List<User> teamMembersUsage() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof UUID userId)) {
            throw new IllegalStateException("User is not authenticated");
        }

        List<UUID> memberIds =
                teamService.getTeamMemberIds(userId);

        List<User> members = new ArrayList<>();

        userRepository.findAllById(memberIds)
                .forEach(members::add);

        return members;
    }
}
