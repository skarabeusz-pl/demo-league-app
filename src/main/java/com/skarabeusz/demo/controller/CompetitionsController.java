package com.skarabeusz.demo.controller;

import com.skarabeusz.demo.model.Competition;
import com.skarabeusz.demo.service.CompetitionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class CompetitionsController {
    
    @Autowired
    private CompetitionService competitionService;

    @RequestMapping("competitions")
    public String competitions(Model model) {
        List<Competition> competitions = competitionService.getAllCompetitionsSorted();
        model.addAttribute("competitions", competitions);
        model.addAttribute("activePage", "competitions");
        return "competitions";
    }
    
    @PostMapping("competitions/create")
    public String createCompetition(@ModelAttribute Competition competition) {
        competitionService.createCompetition(competition);
        return "redirect:/competitions";
    }
    
    @GetMapping("competitions/{id}")
    public String getCompetition(@PathVariable Long id, Model model) {
        Competition competition = competitionService.getCompetitionById(id)
            .orElseThrow(() -> new RuntimeException("Competition not found"));
        model.addAttribute("competition", competition);
        return "competition-detail";
    }
    
}
