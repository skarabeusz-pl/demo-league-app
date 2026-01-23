package com.skarabeusz.demo.service;

import com.skarabeusz.demo.model.Season;
import com.skarabeusz.demo.model.SeasonStatus;
import com.skarabeusz.demo.repository.SeasonRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class SeasonStatusScheduler {
    
    private final SeasonRepository seasonRepository;
    
    public SeasonStatusScheduler(SeasonRepository seasonRepository) {
        this.seasonRepository = seasonRepository;
    }
    
    /**
     * Updates season statuses based on current date
     * Runs daily at midnight
     */
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void updateSeasonStatuses() {
        LocalDate today = LocalDate.now();
        
        // Get all non-archived seasons
        List<Season> seasons = seasonRepository.findAll().stream()
                .filter(s -> s.getStatus() != SeasonStatus.ARCHIVED)
                .toList();
        
        for (Season season : seasons) {
            SeasonStatus newStatus = determineStatus(season, today);
            
            if (newStatus != season.getStatus()) {
                season.setStatus(newStatus);
                seasonRepository.save(season);
            }
        }
    }
    
    /**
     * Determines the appropriate status for a season based on current date
     */
    public SeasonStatus determineStatus(Season season, LocalDate currentDate) {
        // Keep DRAFT status if not yet published (admin hasn't changed it)
        if (season.getStatus() == SeasonStatus.DRAFT) {
            // Auto-transition to REGISTRATION_OPEN if registration period started
            if (!currentDate.isBefore(season.getRegistrationStartDate())) {
                return SeasonStatus.REGISTRATION_OPEN;
            }
            return SeasonStatus.DRAFT;
        }
        
        // Registration open period
        if (!currentDate.isBefore(season.getRegistrationStartDate()) && 
            !currentDate.isAfter(season.getRegistrationEndDate())) {
            return SeasonStatus.REGISTRATION_OPEN;
        }
        
        // Registration closed but season not started
        if (currentDate.isAfter(season.getRegistrationEndDate()) && 
            currentDate.isBefore(season.getStartDate())) {
            return SeasonStatus.REGISTRATION_CLOSED;
        }
        
        // Season in progress
        if (!currentDate.isBefore(season.getStartDate()) && 
            !currentDate.isAfter(season.getEndDate())) {
            return SeasonStatus.IN_PROGRESS;
        }
        
        // Season completed (day after end date)
        if (currentDate.isAfter(season.getEndDate())) {
            return SeasonStatus.COMPLETED;
        }
        
        // Default to current status if no rules match
        return season.getStatus();
    }
    
    /**
     * Manual method to update a specific season's status
     * Can be called on-demand (e.g., when viewing a season)
     */
    @Transactional
    public void updateSeasonStatus(Season season) {
        LocalDate today = LocalDate.now();
        SeasonStatus newStatus = determineStatus(season, today);
        
        if (newStatus != season.getStatus() && season.getStatus() != SeasonStatus.ARCHIVED) {
            season.setStatus(newStatus);
            seasonRepository.save(season);
        }
    }
}
