
package com.gateway.api.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(
    name = "team_members",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_team_member",
            columnNames = {"team_id", "user_id"}
        )
    },
    indexes = {
        @Index(name = "idx_team_members_team_id", columnList = "team_id"),
        @Index(name = "idx_team_members_user_id", columnList = "user_id")
    }
)
public class TeamMember {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "team_id", nullable = false)
    private UUID teamId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "joined_at")
    private OffsetDateTime joinedAt;

    public UUID getId() {
        return id;
    }

    public UUID getTeamId() {
        return teamId;
    }

    public void setTeamId(UUID teamId) {
        this.teamId = teamId;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public OffsetDateTime getJoinedAt() {
        return joinedAt;
    }
}
