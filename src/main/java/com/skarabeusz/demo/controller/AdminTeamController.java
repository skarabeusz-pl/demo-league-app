package com.skarabeusz.demo.controller;

import com.skarabeusz.demo.model.*;
import com.skarabeusz.demo.service.TeamService;
import com.skarabeusz.demo.service.UserService;
import com.skarabeusz.demo.util.Constants;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/teams")
public class AdminTeamController {
    
    private final TeamService teamService;
    private final UserService userService;
    
    public AdminTeamController(TeamService teamService, UserService userService) {
        this.teamService = teamService;
        this.userService = userService;
    }
    
    @GetMapping
    public String listTeams(Model model) {
        model.addAttribute(Constants.ATTR_ACTIVE_PAGE, Constants.ATTR_TEAMS);
        return Constants.VIEW_ADMIN_TEAMS;
    }
    
    @GetMapping("/active")
    public String activeTeams(Model model) {
        List<Team> teams = teamService.getActiveTeams();
        model.addAttribute(Constants.ATTR_TEAMS, teams);
        model.addAttribute(Constants.ATTR_ACTIVE_PAGE, Constants.ATTR_TEAMS);
        model.addAttribute("tab", "active");
        return Constants.VIEW_ADMIN_TEAMS;
    }
    
    @GetMapping("/pending")
    public String pendingTeams(Model model) {
        List<Team> teams = teamService.getPendingTeams();
        model.addAttribute(Constants.ATTR_TEAMS, teams);
        model.addAttribute(Constants.ATTR_ACTIVE_PAGE, Constants.ATTR_TEAMS);
        model.addAttribute("tab", "pending");
        return Constants.VIEW_ADMIN_TEAMS;
    }
    
    @GetMapping("/banned")
    public String bannedTeams(Model model) {
        List<Team> teams = teamService.getBannedTeams();
        model.addAttribute(Constants.ATTR_TEAMS, teams);
        model.addAttribute(Constants.ATTR_ACTIVE_PAGE, Constants.ATTR_TEAMS);
        model.addAttribute("tab", "banned");
        return Constants.VIEW_ADMIN_TEAMS;
    }
    
    @GetMapping("/archived")
    public String archivedTeams(Model model) {
        List<Team> teams = teamService.getArchivedTeams();
        model.addAttribute(Constants.ATTR_TEAMS, teams);
        model.addAttribute(Constants.ATTR_ACTIVE_PAGE, Constants.ATTR_TEAMS);
        model.addAttribute("tab", "archived");
        return Constants.VIEW_ADMIN_TEAMS;
    }
    
    @GetMapping("/rejected")
    public String rejectedTeams(Model model) {
        List<RejectedTeam> teams = teamService.getRejectedTeams();
        model.addAttribute("rejectedTeams", teams);
        model.addAttribute(Constants.ATTR_ACTIVE_PAGE, Constants.ATTR_TEAMS);
        model.addAttribute("tab", "rejected");
        return Constants.VIEW_ADMIN_TEAMS;
    }
    
    @GetMapping("/{id}")
    public String teamDetail(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Team team = teamService.getTeamById(id)
            .orElseThrow(() -> new RuntimeException(Constants.MSG_TEAM_NOT_FOUND));
        
        List<TeamMember> members = teamService.getTeamMembers(team);
        List<User> users = userService.getAllUsers();
        
        model.addAttribute("team", team);
        model.addAttribute("members", members);
        model.addAttribute("users", users);
        model.addAttribute(Constants.ATTR_ACTIVE_PAGE, Constants.ATTR_TEAMS);
        return "admin/team-detail";
    }
    
    @GetMapping("/{id}/edit")
    public String editTeamForm(@PathVariable Long id, Model model) {
        Team team = teamService.getTeamById(id)
            .orElseThrow(() -> new RuntimeException(Constants.MSG_TEAM_NOT_FOUND));
        
        model.addAttribute("team", team);
        model.addAttribute("countries", teamService.getEuropeanCountries());
        model.addAttribute(Constants.ATTR_ACTIVE_PAGE, Constants.ATTR_TEAMS);
        return "admin/team-edit-simple";
    }
    
    @PostMapping("/{id}/edit-basic")
    public String updateTeamBasic(@PathVariable Long id,
                                  @RequestParam String name,
                                  @RequestParam String abbreviation,
                                  @RequestParam String country,
                                  @RequestParam String status,
                                  RedirectAttributes redirectAttributes) {
        try {
            Team team = teamService.getTeamById(id)
                .orElseThrow(() -> new RuntimeException(Constants.MSG_TEAM_NOT_FOUND));
            
            team.setName(name);
            team.setAbbreviation(abbreviation);
            team.setCountry(country);
            team.setStatus(TeamStatus.valueOf(status));
            
            teamService.updateTeam(team, null);
            redirectAttributes.addFlashAttribute(Constants.ATTR_SUCCESS, "Basic information updated successfully");
            return Constants.REDIRECT_ADMIN_TEAMS + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(Constants.ATTR_ERROR, e.getMessage());
            return Constants.REDIRECT_ADMIN_TEAMS + id + Constants.PATH_EDIT;
        }
    }
    
    @PostMapping("/{id}/edit-logo")
    public String updateTeamLogo(@PathVariable Long id,
                                 @RequestParam MultipartFile logo,
                                 RedirectAttributes redirectAttributes) {
        try {
            Team team = teamService.getTeamById(id)
                .orElseThrow(() -> new RuntimeException(Constants.MSG_TEAM_NOT_FOUND));
            
            teamService.updateTeam(team, logo);
            redirectAttributes.addFlashAttribute(Constants.ATTR_SUCCESS, "Logo updated successfully");
            return Constants.REDIRECT_ADMIN_TEAMS + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(Constants.ATTR_ERROR, e.getMessage());
            return Constants.REDIRECT_ADMIN_TEAMS + id + Constants.PATH_EDIT;
        }
    }
    
    @PostMapping("/{id}/edit-social")
    public String updateTeamSocial(@PathVariable Long id,
                                   @RequestParam(required = false) String twitterUrl,
                                   @RequestParam(required = false) String facebookUrl,
                                   @RequestParam(required = false) String twitchUrl,
                                   @RequestParam(required = false) String youtubeUrl,
                                   @RequestParam(required = false) String tiktokUrl,
                                   @RequestParam(required = false) String instagramUrl,
                                   RedirectAttributes redirectAttributes) {
        try {
            Team team = teamService.getTeamById(id)
                .orElseThrow(() -> new RuntimeException(Constants.MSG_TEAM_NOT_FOUND));
            
            team.setTwitterUrl(twitterUrl);
            team.setFacebookUrl(facebookUrl);
            team.setTwitchUrl(twitchUrl);
            team.setYoutubeUrl(youtubeUrl);
            team.setTiktokUrl(tiktokUrl);
            team.setInstagramUrl(instagramUrl);
            
            teamService.updateTeam(team, null);
            redirectAttributes.addFlashAttribute(Constants.ATTR_SUCCESS, "Social media links updated successfully");
            return Constants.REDIRECT_ADMIN_TEAMS + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(Constants.ATTR_ERROR, e.getMessage());
            return Constants.REDIRECT_ADMIN_TEAMS + id + Constants.PATH_EDIT;
        }
    }
    
    @PostMapping("/{id}/change-owner")
    public String changeOwner(@PathVariable Long id,
                             @RequestParam Long ownerId,
                             RedirectAttributes redirectAttributes) {
        try {
            teamService.transferOwnership(id, ownerId);
            redirectAttributes.addFlashAttribute(Constants.ATTR_SUCCESS, "Team owner changed successfully");
            return Constants.REDIRECT_ADMIN_TEAMS + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(Constants.ATTR_ERROR, e.getMessage());
            return Constants.REDIRECT_ADMIN_TEAMS + id;
        }
    }
    
    @PostMapping("/{id}/approve")
    public String approveTeam(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            teamService.approveTeam(id);
            redirectAttributes.addFlashAttribute(Constants.ATTR_SUCCESS, "Team approved successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(Constants.ATTR_ERROR, e.getMessage());
        }
        return Constants.REDIRECT_ADMIN_TEAMS_PENDING;
    }
    
    @PostMapping("/{id}/reject")
    public String rejectTeam(@PathVariable Long id,
                            @RequestParam(required = false) String reason,
                            RedirectAttributes redirectAttributes) {
        try {
            teamService.rejectTeam(id, reason != null ? reason : "No reason provided");
            redirectAttributes.addFlashAttribute(Constants.ATTR_SUCCESS, "Team rejected");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(Constants.ATTR_ERROR, e.getMessage());
        }
        return Constants.REDIRECT_ADMIN_TEAMS_PENDING;
    }
    
    @PostMapping("/{id}/ban")
    public String banTeam(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            teamService.banTeam(id);
            redirectAttributes.addFlashAttribute(Constants.ATTR_SUCCESS, "Team banned successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(Constants.ATTR_ERROR, e.getMessage());
        }
        return Constants.REDIRECT_ADMIN_TEAMS_ACTIVE;
    }
    
    @PostMapping("/{id}/unban")
    public String unbanTeam(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            teamService.unbanTeam(id);
            redirectAttributes.addFlashAttribute(Constants.ATTR_SUCCESS, "Team unbanned successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(Constants.ATTR_ERROR, e.getMessage());
        }
        return Constants.REDIRECT_ADMIN_TEAMS_BANNED;
    }
    
    @PostMapping("/{id}/delete")
    public String deleteTeam(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            teamService.deleteTeam(id);
            redirectAttributes.addFlashAttribute(Constants.ATTR_SUCCESS, "Team deleted successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(Constants.ATTR_ERROR, e.getMessage());
        }
        return Constants.REDIRECT_ADMIN_TEAMS_ACTIVE;
    }
    
    @PostMapping("/rejected/{id}/activate")
    public String activateRejectedTeam(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            teamService.makeRejectedTeamActive(id);
            redirectAttributes.addFlashAttribute(Constants.ATTR_SUCCESS, "Team activated successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(Constants.ATTR_ERROR, e.getMessage());
        }
        return Constants.REDIRECT_ADMIN_TEAMS_REJECTED;
    }
}
