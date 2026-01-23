package com.skarabeusz.demo.service;

import com.skarabeusz.demo.dto.SeasonCreateRequest;
import com.skarabeusz.demo.model.*;
import com.skarabeusz.demo.repository.DivisionRepository;
import com.skarabeusz.demo.repository.SeasonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class SeasonService {
    
    private final SeasonRepository seasonRepository;
    private final DivisionRepository divisionRepository;
    
    public SeasonService(SeasonRepository seasonRepository, DivisionRepository divisionRepository) {
        this.seasonRepository = seasonRepository;
        this.divisionRepository = divisionRepository;
    }
    
    public List<Season> getSeasonsByCompetition(Competition competition) {
        return seasonRepository.findByCompetitionOrderBySeasonNumberDesc(competition);
    }
    
    public Optional<Season> getSeasonById(Long id) {
        return seasonRepository.findById(id);
    }
    
    public Optional<Season> getActiveSeason(Competition competition) {
        return seasonRepository.findFirstByCompetitionAndStatusOrderBySeasonNumberDesc(
                competition, SeasonStatus.IN_PROGRESS);
    }
    
    public List<Season> getSeasonsByStatus(SeasonStatus status) {
        return seasonRepository.findByStatus(status);
    }
    
    @Transactional
    public Season createSeason(Competition competition, SeasonCreateRequest request,
                               List<DivisionConfig> divisionConfigs) {
        
        // Determine season number
        List<Season> existingSeasons = seasonRepository.findByCompetitionOrderBySeasonNumberDesc(competition);
        Integer seasonNumber = existingSeasons.isEmpty() ? 1 : existingSeasons.get(0).getSeasonNumber() + 1;
        
        // Create season
        Season season = new Season(competition, seasonNumber, request.getName());
        season.setShortName(request.getShortName());
        season.setStartDate(request.getStartDate());
        season.setEndDate(request.getEndDate());
        season.setRegistrationStartDate(request.getRegistrationStartDate());
        season.setRegistrationEndDate(request.getRegistrationEndDate());
        season.setMatchesPerOpponent(request.getMatchesPerOpponent());
        season.setIsOpen(request.getIsOpen());
        season.setStatus(SeasonStatus.DRAFT);
        
        season = seasonRepository.save(season);
        
        // Create divisions
        for (DivisionConfig config : divisionConfigs) {
            Division division = new Division(
                    season,
                    config.getDivisionNumber(),
                    config.getName(),
                    config.getMaxTeams()
            );
            division.setShortName(config.getShortName());
            division.setTeamsPromoted(config.getTeamsPromoted());
            division.setTeamsRelegated(config.getTeamsRelegated());
            
            divisionRepository.save(division);
        }
        
        return season;
    }
    
    @Transactional
    public Season updateSeasonStatus(Long seasonId, SeasonStatus status) {
        Season season = seasonRepository.findById(seasonId)
                .orElseThrow(() -> new IllegalArgumentException("Season not found with id: " + seasonId));
        
        season.setStatus(status);
        return seasonRepository.save(season);
    }
    
    @Transactional
    public Season updateSeason(Season season) {
        return seasonRepository.save(season);
    }
    
    @Transactional
    public void deleteSeason(Long seasonId) {
        seasonRepository.deleteById(seasonId);
    }
    
    // Helper class for division configuration
    public static class DivisionConfig {
        private Integer divisionNumber;
        private String name;
        private String shortName;
        private Integer maxTeams;
        private Integer teamsPromoted;
        private Integer teamsRelegated;
        
        public DivisionConfig() {
            // Default constructor for bean creation
            this.teamsPromoted = 0;
            this.teamsRelegated = 0;
        }
        
        public DivisionConfig(Integer divisionNumber, String name, Integer maxTeams) {
            this.divisionNumber = divisionNumber;
            this.name = name;
            this.maxTeams = maxTeams;
            this.teamsPromoted = 0;
            this.teamsRelegated = 0;
        }
        
        // Getters and Setters
        public Integer getDivisionNumber() {
            return divisionNumber;
        }
        
        public void setDivisionNumber(Integer divisionNumber) {
            this.divisionNumber = divisionNumber;
        }
        
        public String getName() {
            return name;
        }
        
        public void setName(String name) {
            this.name = name;
        }
        
        public String getShortName() {
            return shortName;
        }
        
        public void setShortName(String shortName) {
            this.shortName = shortName;
        }
        
        public Integer getMaxTeams() {
            return maxTeams;
        }
        
        public void setMaxTeams(Integer maxTeams) {
            this.maxTeams = maxTeams;
        }
        
        public Integer getTeamsPromoted() {
            return teamsPromoted;
        }
        
        public void setTeamsPromoted(Integer teamsPromoted) {
            this.teamsPromoted = teamsPromoted;
        }
        
        public Integer getTeamsRelegated() {
            return teamsRelegated;
        }
        
        public void setTeamsRelegated(Integer teamsRelegated) {
            this.teamsRelegated = teamsRelegated;
        }
    }
}
