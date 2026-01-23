package com.skarabeusz.demo.controller;

import com.skarabeusz.demo.model.*;
import com.skarabeusz.demo.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/competitions")
public class AdminCompetitionController {
    
    private static final String ATTR_COMPETITIONS = "competitions";
    private static final String ATTR_ACTIVE_PAGE = "activePage";
    private static final String ATTR_SUCCESS = "success";
    private static final String ATTR_ERROR = "error";
    private static final String REDIRECT_ADMIN_COMPETITIONS = "redirect:/admin/competitions";
    private static final String REDIRECT_ADMIN_COMPETITIONS_DETAIL = "redirect:/admin/competitions/";
    
    private final CompetitionService competitionService;
    private final SystemService systemService;
    private final SeasonService seasonService;

    public AdminCompetitionController(CompetitionService competitionService, SystemService systemService, 
                                     SeasonService seasonService) {
        this.competitionService = competitionService;
        this.systemService = systemService;
        this.seasonService = seasonService;
    }
    
    @GetMapping
    public String listCompetitions(Model model) {
        List<CompetitionSystem> systems = systemService.getAllSystems();
        model.addAttribute("systems", systems);
        model.addAttribute(ATTR_ACTIVE_PAGE, ATTR_COMPETITIONS);
        return "admin/competitions";
    }
    
    @GetMapping("/create")
    public String showCreateForm(@RequestParam(required = false) Long systemId, 
                                  Model model, 
                                  RedirectAttributes redirectAttributes) {
        try {
            List<CompetitionSystem> systems = systemService.getAllSystems();
            model.addAttribute("systems", systems);
            
            if (systemId != null) {
                CompetitionSystem system = systemService.getSystemById(systemId)
                        .orElseThrow(() -> new IllegalArgumentException("System not found"));
                model.addAttribute("selectedSystem", system);
            }
            
            model.addAttribute("competitionTypes", CompetitionType.values());
            model.addAttribute(ATTR_ACTIVE_PAGE, ATTR_COMPETITIONS);
            return "admin/competition-create";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(ATTR_ERROR, e.getMessage());
            return REDIRECT_ADMIN_COMPETITIONS;
        }
    }
    
    @PostMapping("/create")
    public String createCompetition(@RequestParam Long systemId,
                                    @RequestParam String name,
                                    @RequestParam(required = false) String shortName,
                                    @RequestParam CompetitionType type,
                                    @RequestParam(required = false) String logoUrl,
                                    RedirectAttributes redirectAttributes) {
        try {
            CompetitionSystem system = systemService.getSystemById(systemId)
                    .orElseThrow(() -> new IllegalArgumentException("System not found"));
            
            Competition competition = competitionService.createCompetition(
                    system, name, shortName, type, logoUrl);
            
            redirectAttributes.addFlashAttribute(ATTR_SUCCESS, "Competition created successfully!");
            return REDIRECT_ADMIN_COMPETITIONS_DETAIL + competition.getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(ATTR_ERROR, "Error creating competition: " + e.getMessage());
            return "redirect:/admin/competitions/create?systemId=" + systemId;
        }
    }
    
    @GetMapping("/{id}")
    public String viewCompetition(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Competition competition = competitionService.getCompetitionById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Competition not found"));
            
            List<Season> seasons = seasonService.getSeasonsByCompetition(competition);
            
            model.addAttribute("competition", competition);
            model.addAttribute("seasons", seasons);
            model.addAttribute(ATTR_ACTIVE_PAGE, ATTR_COMPETITIONS);
            return "admin/competition-detail";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(ATTR_ERROR, e.getMessage());
            return REDIRECT_ADMIN_COMPETITIONS;
        }
    }
    
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Competition competition = competitionService.getCompetitionById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Competition not found"));
            
            model.addAttribute("competition", competition);
            model.addAttribute(ATTR_ACTIVE_PAGE, ATTR_COMPETITIONS);
            return "admin/competition-edit";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(ATTR_ERROR, e.getMessage());
            return REDIRECT_ADMIN_COMPETITIONS;
        }
    }
    
    @PostMapping("/{id}/edit")
    public String updateCompetition(@PathVariable Long id,
                                    @RequestParam String name,
                                    @RequestParam(required = false) String shortName,
                                    @RequestParam(required = false) String logoUrl,
                                    RedirectAttributes redirectAttributes) {
        try {
            competitionService.updateCompetition(id, name, shortName, logoUrl);
            redirectAttributes.addFlashAttribute(ATTR_SUCCESS, "Competition updated successfully!");
            return REDIRECT_ADMIN_COMPETITIONS_DETAIL + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(ATTR_ERROR, "Error updating competition: " + e.getMessage());
            return REDIRECT_ADMIN_COMPETITIONS_DETAIL + id + "/edit";
        }
    }
    
    @PostMapping("/{id}/delete")
    public String deleteCompetition(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            competitionService.deleteCompetition(id);
            redirectAttributes.addFlashAttribute(ATTR_SUCCESS, "Competition deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(ATTR_ERROR, "Error deleting competition: " + e.getMessage());
        }
        return REDIRECT_ADMIN_COMPETITIONS;
    }
}
