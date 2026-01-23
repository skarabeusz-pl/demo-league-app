package com.skarabeusz.demo.controller;

import com.skarabeusz.demo.dto.SeasonCreateRequest;
import com.skarabeusz.demo.model.*;
import com.skarabeusz.demo.service.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/admin/seasons")
public class AdminSeasonController {
    
    private static final String ATTR_COMPETITIONS = "competitions";
    private static final String ATTR_ACTIVE_PAGE = "activePage";
    private static final String ATTR_SUCCESS = "success";
    private static final String ATTR_ERROR = "error";
    private static final String REDIRECT_ADMIN_COMPETITIONS = "redirect:/admin/competitions";
    private static final String REDIRECT_ADMIN_SEASONS_DETAIL = "redirect:/admin/seasons/";
    private static final String MSG_SEASON_NOT_FOUND = "Season not found";
    
    private final SeasonService seasonService;
    private final CompetitionService competitionService;
    private final SeasonStatusScheduler seasonStatusScheduler;

    public AdminSeasonController(SeasonService seasonService, CompetitionService competitionService,
                                SeasonStatusScheduler seasonStatusScheduler) {
        this.seasonService = seasonService;
        this.competitionService = competitionService;
        this.seasonStatusScheduler = seasonStatusScheduler;
    }
    
    @GetMapping("/create")
    public String showCreateForm(@RequestParam Long competitionId,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        try {
            Competition competition = competitionService.getCompetitionById(competitionId)
                    .orElseThrow(() -> new IllegalArgumentException("Competition not found"));
            
            model.addAttribute("competition", competition);
            model.addAttribute(ATTR_ACTIVE_PAGE, ATTR_COMPETITIONS);
            return "admin/season-create";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(ATTR_ERROR, e.getMessage());
            return REDIRECT_ADMIN_COMPETITIONS;
        }
    }
    
    @PostMapping("/create")
    public String createSeason(@RequestParam Long competitionId,
                               @RequestParam String name,
                               @RequestParam(required = false) String shortName,
                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate registrationStartDate,
                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate registrationEndDate,
                               @RequestParam Integer matchesPerOpponent,
                               @RequestParam(defaultValue = "true") Boolean isOpen,
                               @RequestParam(value = "divisionNumber[]", required = false) List<Integer> divisionNumbers,
                               @RequestParam(value = "divisionName[]", required = false) List<String> divisionNames,
                               @RequestParam(value = "divisionShortName[]", required = false) List<String> divisionShortNames,
                               @RequestParam(value = "divisionMaxTeams[]", required = false) List<Integer> divisionMaxTeams,
                               @RequestParam(value = "divisionTeamsPromoted[]", required = false) List<Integer> divisionTeamsPromoted,
                               @RequestParam(value = "divisionTeamsRelegated[]", required = false) List<Integer> divisionTeamsRelegated,
                               RedirectAttributes redirectAttributes) {
        try {
            Competition competition = competitionService.getCompetitionById(competitionId)
                    .orElseThrow(() -> new IllegalArgumentException("Competition not found"));
            
            // Build division configs
            List<SeasonService.DivisionConfig> divisionConfigs = new ArrayList<>();
            if (divisionNumbers != null && !divisionNumbers.isEmpty()) {
                for (int i = 0; i < divisionNumbers.size(); i++) {
                    SeasonService.DivisionConfig config = new SeasonService.DivisionConfig();
                    config.setDivisionNumber(divisionNumbers.get(i));
                    config.setName(divisionNames.get(i));
                    config.setShortName(divisionShortNames.get(i));
                    config.setMaxTeams(divisionMaxTeams.get(i));
                    config.setTeamsPromoted(divisionTeamsPromoted.get(i));
                    config.setTeamsRelegated(divisionTeamsRelegated.get(i));
                    divisionConfigs.add(config);
                }
            }
            
            // Create SeasonCreateRequest DTO
            SeasonCreateRequest request = new SeasonCreateRequest();
            request.setName(name);
            request.setShortName(shortName);
            request.setStartDate(startDate);
            request.setEndDate(endDate);
            request.setRegistrationStartDate(registrationStartDate);
            request.setRegistrationEndDate(registrationEndDate);
            request.setMatchesPerOpponent(matchesPerOpponent);
            request.setIsOpen(isOpen);
            
            Season season = seasonService.createSeason(competition, request, divisionConfigs);
            
            redirectAttributes.addFlashAttribute(ATTR_SUCCESS, "Season created successfully!");
            return REDIRECT_ADMIN_SEASONS_DETAIL + season.getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(ATTR_ERROR, "Error creating season: " + e.getMessage());
            return "redirect:/admin/seasons/create?competitionId=" + competitionId;
        }
    }
    
    @GetMapping("/{id}")
    public String viewSeason(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Season season = seasonService.getSeasonById(id)
                    .orElseThrow(() -> new IllegalArgumentException(MSG_SEASON_NOT_FOUND));
            
            // Update status based on current date
            seasonStatusScheduler.updateSeasonStatus(season);
            
            model.addAttribute("season", season);
            model.addAttribute(ATTR_ACTIVE_PAGE, ATTR_COMPETITIONS);
            return "admin/season-detail";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(ATTR_ERROR, e.getMessage());
            return REDIRECT_ADMIN_COMPETITIONS;
        }
    }
    
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Season season = seasonService.getSeasonById(id)
                    .orElseThrow(() -> new IllegalArgumentException(MSG_SEASON_NOT_FOUND));
            
            model.addAttribute("season", season);
            model.addAttribute(ATTR_ACTIVE_PAGE, ATTR_COMPETITIONS);
            return "admin/season-edit";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(ATTR_ERROR, e.getMessage());
            return REDIRECT_ADMIN_COMPETITIONS;
        }
    }
    
    @PostMapping("/{id}/edit")
    public String updateSeason(@PathVariable Long id,
                               @RequestParam String name,
                               @RequestParam(required = false) String shortName,
                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate registrationStartDate,
                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate registrationEndDate,
                               @RequestParam Integer matchesPerOpponent,
                               @RequestParam(defaultValue = "true") Boolean isOpen,
                               RedirectAttributes redirectAttributes) {
        try {
            Season season = seasonService.getSeasonById(id)
                    .orElseThrow(() -> new IllegalArgumentException(MSG_SEASON_NOT_FOUND));
            
            season.setName(name);
            season.setShortName(shortName);
            season.setStartDate(startDate);
            season.setEndDate(endDate);
            season.setRegistrationStartDate(registrationStartDate);
            season.setRegistrationEndDate(registrationEndDate);
            season.setMatchesPerOpponent(matchesPerOpponent);
            season.setIsOpen(isOpen);
            
            seasonService.updateSeason(season);
            
            redirectAttributes.addFlashAttribute(ATTR_SUCCESS, "Season updated successfully!");
            return REDIRECT_ADMIN_SEASONS_DETAIL + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(ATTR_ERROR, "Error updating season: " + e.getMessage());
            return REDIRECT_ADMIN_SEASONS_DETAIL + id + "/edit";
        }
    }
    
    @PostMapping("/{id}/archive")
    public String archiveSeason(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Season season = seasonService.getSeasonById(id)
                    .orElseThrow(() -> new IllegalArgumentException(MSG_SEASON_NOT_FOUND));
            
            // Only allow archiving of COMPLETED seasons
            if (season.getStatus() != SeasonStatus.COMPLETED) {
                redirectAttributes.addFlashAttribute(ATTR_ERROR, "Only completed seasons can be archived");
                return REDIRECT_ADMIN_SEASONS_DETAIL + id;
            }
            
            season.setStatus(SeasonStatus.ARCHIVED);
            seasonService.updateSeason(season);
            
            redirectAttributes.addFlashAttribute(ATTR_SUCCESS, "Season archived successfully!");
            return REDIRECT_ADMIN_SEASONS_DETAIL + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(ATTR_ERROR, "Error archiving season: " + e.getMessage());
            return REDIRECT_ADMIN_SEASONS_DETAIL + id;
        }
    }
}
