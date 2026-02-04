package com.skarabeusz.demo.controller;

import com.skarabeusz.demo.model.Team;
import com.skarabeusz.demo.model.User;
import com.skarabeusz.demo.service.TeamService;
import com.skarabeusz.demo.service.UserService;
import com.skarabeusz.demo.util.Constants;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class DatabaseController {
    
    private final UserService userService;
    private final TeamService teamService;
    
    public DatabaseController(UserService userService, TeamService teamService) {
        this.userService = userService;
        this.teamService = teamService;
    }
    
    @GetMapping("/database/players")
    public String showPlayers(@RequestParam(required = false) String search, Model model) {
        List<User> players;
        
        if (search != null && !search.trim().isEmpty()) {
            players = userService.searchUsers(search);
        } else {
            players = userService.getAllUsers();
        }
        
        model.addAttribute("players", players);
        model.addAttribute("search", search);
        model.addAttribute(Constants.ATTR_ACTIVE_PAGE, "database");
        return "database-players";
    }
    
    @GetMapping("/database/teams")
    public String showTeams(@RequestParam(required = false) String search, Model model) {
        List<Team> teams;
        
        if (search != null && !search.trim().isEmpty()) {
            teams = teamService.searchTeams(search);
        } else {
            teams = teamService.getAllTeams();
        }
        
        model.addAttribute("teams", teams);
        model.addAttribute("search", search);
        model.addAttribute(Constants.ATTR_ACTIVE_PAGE, "database");
        return "database-teams";
    }
}
