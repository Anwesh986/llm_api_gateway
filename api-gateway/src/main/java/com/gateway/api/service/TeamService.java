
package com.gateway.api.service;

import com.gateway.api.entity.TeamMember;
import com.gateway.api.repository.TeamMemberRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class TeamService {

    private final TeamMemberRepository teamMemberRepository;

    public TeamService(TeamMemberRepository teamMemberRepository) {
        this.teamMemberRepository = teamMemberRepository;
    }

    public List<UUID> getTeamMemberIds(UUID userId) {

        List<TeamMember> memberships =
                teamMemberRepository.findByUserId(userId);

        if (memberships.isEmpty()) {
            return List.of();
        }

        // For now, use the first team the authenticated user belongs to.
        UUID teamId = memberships.get(0).getTeamId();

        return teamMemberRepository.findByTeamId(teamId)
                .stream()
                .map(TeamMember::getUserId)
                .distinct()
                .toList();
    }
}
