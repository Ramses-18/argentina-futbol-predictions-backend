package com.futbolpred.service;

import com.futbolpred.dto.TeamRequest;
import com.futbolpred.dto.TeamResponse;
import com.futbolpred.model.Team;
import com.futbolpred.repository.TeamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamRepository teamRepository;

    @Transactional(readOnly = true)
    public List<TeamResponse> getAllTeams() {
        return teamRepository.findAllByOrderByNameAsc().stream()
                .map(this::toTeamResponse)
                .toList();
    }

    @Transactional
    public TeamResponse createTeam(TeamRequest request) {
        Team team = Team.builder()
                .name(request.getName())
                .shortName(request.getShortName())
                .logoUrl(request.getLogoUrl())
                .build();

        team = teamRepository.save(team);
        return toTeamResponse(team);
    }

    private TeamResponse toTeamResponse(Team team) {
        return TeamResponse.builder()
                .id(team.getId())
                .name(team.getName())
                .shortName(team.getShortName())
                .logoUrl(team.getLogoUrl())
                .build();
    }
}