package com.skarabeusz.demo.service;

import com.skarabeusz.demo.model.Competition;
import com.skarabeusz.demo.model.CompetitionType;
import com.skarabeusz.demo.model.CompetitionSystem;
import com.skarabeusz.demo.repository.CompetitionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CompetitionService {
    
    private final CompetitionRepository competitionRepository;
    
    public CompetitionService(CompetitionRepository competitionRepository) {
        this.competitionRepository = competitionRepository;
    }
    
    public List<Competition> getAllCompetitions() {
        return competitionRepository.findAll();
    }
    
    public List<Competition> getAllCompetitionsSorted() {
        return competitionRepository.findAllByOrderByNameAsc();
    }
    
    public Optional<Competition> getCompetitionById(Long id) {
        return competitionRepository.findById(id);
    }
    
    public List<Competition> getCompetitionsBySystem(CompetitionSystem system) {
        return competitionRepository.findBySystem(system);
    }
    
    public List<Competition> searchCompetitionsByName(String name) {
        return competitionRepository.findByNameContainingIgnoreCase(name);
    }
    
    public Competition createCompetition(CompetitionSystem system, String name, String shortName, CompetitionType type, String logoUrl) {
        Competition competition = new Competition(system, name, type);
        competition.setShortName(shortName);
        competition.setLogoUrl(logoUrl);
        return competitionRepository.save(competition);
    }
    
    public Competition updateCompetition(Long id, String name, String shortName, String logoUrl) {
        Competition competition = competitionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Competition not found with id: " + id));
        
        competition.setName(name);
        competition.setShortName(shortName);
        competition.setLogoUrl(logoUrl);
        
        return competitionRepository.save(competition);
    }
    
    public void deleteCompetition(Long id) {
        competitionRepository.deleteById(id);
    }
}
