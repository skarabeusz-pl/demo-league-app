package com.skarabeusz.demo.controller;

import com.skarabeusz.demo.dto.CompetitionSystemGroup;
import com.skarabeusz.demo.model.Competition;
import com.skarabeusz.demo.service.CompetitionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class CompetitionsController {
    
    private static final String ATTR_COMPETITIONS = "competitions";
    private static final String ATTR_COMPETITION_GROUPS = "competitionGroups";
    private static final String ATTR_ACTIVE_PAGE = "activePage";
    
    private final CompetitionService competitionService;
    
    public CompetitionsController(CompetitionService competitionService) {
        this.competitionService = competitionService;
    }

    @RequestMapping("competitions")
    public String competitions(Model model) {
        List<CompetitionSystemGroup> competitionGroups = competitionService.getActiveCompetitionsGroupedBySystem();
        int totalCompetitions = competitionGroups.stream()
            .mapToInt(group -> group.getCompetitions().size())
            .sum();
        
        model.addAttribute(ATTR_COMPETITION_GROUPS, competitionGroups);
        model.addAttribute("totalCompetitions", totalCompetitions);
        model.addAttribute(ATTR_ACTIVE_PAGE, ATTR_COMPETITIONS);
        return ATTR_COMPETITIONS;
    }
    
    @GetMapping("competitions/{id}")
    public String getCompetition(@PathVariable Long id, Model model) {
        Competition competition = competitionService.getCompetitionById(id)
            .orElseThrow(() -> new RuntimeException("Competition not found"));
        model.addAttribute("competition", competition);
        return "competition-detail";
    }
    
}
