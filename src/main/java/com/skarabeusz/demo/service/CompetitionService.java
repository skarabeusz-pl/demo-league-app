package com.skarabeusz.demo.service;

import com.skarabeusz.demo.model.Competition;
import com.skarabeusz.demo.model.Team;
import com.skarabeusz.demo.repository.CompetitionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CompetitionService {
    
    @Autowired
    private CompetitionRepository competitionRepository;
    
    public List<Competition> getAllCompetitions() {
        return competitionRepository.findAll();
    }
    
    public List<Competition> getAllCompetitionsSorted() {
        return competitionRepository.findAllByOrderByNameAsc();
    }
    
    public Optional<Competition> getCompetitionById(Long id) {
        return competitionRepository.findById(id);
    }
    
    public List<Competition> getCompetitionsByType(String type) {
        return competitionRepository.findByType(type);
    }
    
    public List<Competition> searchCompetitionsByName(String name) {
        return competitionRepository.findByNameContainingIgnoreCase(name);
    }
    
    public Competition createCompetition(Competition competition) {
        return competitionRepository.save(competition);
    }
    
    public Competition updateCompetition(Long id, Competition competitionDetails) {
        Competition competition = competitionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Competition not found with id: " + id));
        
        competition.setName(competitionDetails.getName());
        competition.setType(competitionDetails.getType());
        competition.setLogoUrl(competitionDetails.getLogoUrl());
        
        return competitionRepository.save(competition);
    }
    
    public void deleteCompetition(Long id) {
        competitionRepository.deleteById(id);
    }
    
    public Competition addTeamToCompetition(Long competitionId, Team team) {
        Competition competition = competitionRepository.findById(competitionId)
            .orElseThrow(() -> new RuntimeException("Competition not found with id: " + competitionId));
        
        competition.addTeam(team);
        return competitionRepository.save(competition);
    }
    
    public Competition removeTeamFromCompetition(Long competitionId, Team team) {
        Competition competition = competitionRepository.findById(competitionId)
            .orElseThrow(() -> new RuntimeException("Competition not found with id: " + competitionId));
        
        competition.removeTeam(team);
        return competitionRepository.save(competition);
    }
}
