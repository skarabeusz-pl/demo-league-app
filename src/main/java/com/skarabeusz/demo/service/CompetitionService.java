package com.skarabeusz.demo.service;

import com.skarabeusz.demo.dto.CompetitionSystemGroup;
import com.skarabeusz.demo.model.Competition;
import com.skarabeusz.demo.model.CompetitionType;
import com.skarabeusz.demo.model.CompetitionSystem;
import com.skarabeusz.demo.model.SeasonStatus;
import com.skarabeusz.demo.repository.CompetitionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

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
    
    /**
     * Get all competitions with active seasons (excluding DRAFT status).
     * Competitions are grouped by their CompetitionSystem and sorted alphabetically.
     * @return List of CompetitionSystemGroup objects, each containing a system and its active competitions
     */
    public List<CompetitionSystemGroup> getActiveCompetitionsGroupedBySystem() {
        // Define the statuses we want to include (all except DRAFT)
        List<SeasonStatus> activeStatuses = Arrays.asList(
            SeasonStatus.REGISTRATION_OPEN,
            SeasonStatus.REGISTRATION_CLOSED,
            SeasonStatus.IN_PROGRESS,
            SeasonStatus.COMPLETED,
            SeasonStatus.ARCHIVED
        );
        
        // Get all competitions that have at least one season with active status
        List<Competition> activeCompetitions = competitionRepository.findCompetitionsWithSeasonStatusIn(activeStatuses);
        
        // Group competitions by their system and sort both systems and competitions
        Map<CompetitionSystem, List<Competition>> competitionsBySystem = activeCompetitions.stream()
            .collect(Collectors.groupingBy(
                Competition::getSystem,
                () -> new TreeMap<>(Comparator.comparing(CompetitionSystem::getName)),
                Collectors.collectingAndThen(
                    Collectors.toList(),
                    list -> list.stream()
                        .sorted(Comparator.comparing(Competition::getName))
                        .collect(Collectors.toList())
                )
            ));
        
        // Convert to CompetitionSystemGroup objects
        return competitionsBySystem.entrySet().stream()
            .map(entry -> {
                CompetitionSystemGroup group = new CompetitionSystemGroup(entry.getKey());
                group.setCompetitions(entry.getValue());
                return group;
            })
            .collect(Collectors.toList());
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
