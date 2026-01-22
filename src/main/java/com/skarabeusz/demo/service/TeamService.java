package com.skarabeusz.demo.service;

import com.skarabeusz.demo.model.Team;
import com.skarabeusz.demo.repository.TeamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TeamService {
    
    @Autowired
    private TeamRepository teamRepository;
    
    public List<Team> getAllTeams() {
        return teamRepository.findAll();
    }
    
    public List<Team> getAllTeamsSorted() {
        return teamRepository.findAllByOrderByNameAsc();
    }
    
    public Optional<Team> getTeamById(Long id) {
        return teamRepository.findById(id);
    }
    
    public List<Team> searchTeamsByName(String name) {
        return teamRepository.findByNameContainingIgnoreCase(name);
    }
    
    public Team createTeam(Team team) {
        return teamRepository.save(team);
    }
    
    public Team updateTeam(Long id, Team teamDetails) {
        Team team = teamRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Team not found with id: " + id));
        
        team.setName(teamDetails.getName());
        team.setLogoUrl(teamDetails.getLogoUrl());
        
        return teamRepository.save(team);
    }
    
    public void deleteTeam(Long id) {
        teamRepository.deleteById(id);
    }
}
