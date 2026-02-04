package com.skarabeusz.demo.controller;

import com.skarabeusz.demo.model.*;
import com.skarabeusz.demo.service.TeamService;
import com.skarabeusz.demo.util.Constants;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
public class MyTeamController {
    
    private final TeamService teamService;
    
    public MyTeamController(TeamService teamService) {
        this.teamService = teamService;
    }
    
    @GetMapping("/my-team")
    public String myTeam(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute(Constants.SESSION_USER);
        if (currentUser == null) {
            return Constants.REDIRECT_LOGIN;
        }
        
        // Check if user is in a team
        Optional<TeamMember> membershipOpt = teamService.getUserTeamMembership(currentUser);
        
        if (membershipOpt.isPresent()) {
            TeamMember membership = membershipOpt.get();
            Team team = membership.getTeam();
            
            model.addAttribute("team", team);
            model.addAttribute("membership", membership);
            model.addAttribute("isManager", membership.getRole() == TeamRole.MANAGER);
            model.addAttribute("isCoManager", membership.getRole() == TeamRole.CO_MANAGER);
            model.addAttribute("canManage", teamService.canManageTeam(currentUser, team));
            model.addAttribute("isMember", true);
            
            // Get roster
            Map<PlayerPosition, List<TeamMember>> roster = teamService.getTeamRoster(team);
            model.addAttribute("roster", roster);
            
            // Get pending join requests (only for managers)
            if (teamService.canManageTeam(currentUser, team)) {
                List<JoinRequest> pendingRequests = teamService.getPendingJoinRequests(team);
                model.addAttribute("pendingRequests", pendingRequests);
            }
            
            return Constants.VIEW_MY_TEAM;
        }
        
        // Check if user has a pending join request
        Optional<JoinRequest> pendingRequestOpt = teamService.getUserPendingRequest(currentUser);
        if (pendingRequestOpt.isPresent()) {
            model.addAttribute("pendingRequest", pendingRequestOpt.get());
        }
        
        model.addAttribute(Constants.ATTR_ACTIVE_PAGE, Constants.VIEW_MY_TEAM);
        return Constants.VIEW_MY_TEAM;
    }
    
    @GetMapping("/teams/{teamId}")
    public String viewTeam(@PathVariable Long teamId, HttpSession session, Model model) {
        // Get the team
        Team team = teamService.getTeamById(teamId)
            .orElseThrow(() -> new RuntimeException("Team not found"));
        
        // Get current user (can be null for non-logged in users)
        User currentUser = (User) session.getAttribute(Constants.SESSION_USER);
        
        // Check if user is a member of this team
        boolean isMember = false;
        TeamMember membership = null;
        boolean canManage = false;
        boolean isManager = false;
        boolean isCoManager = false;
        
        if (currentUser != null) {
            Optional<TeamMember> membershipOpt = teamService.getUserTeamMembership(currentUser);
            if (membershipOpt.isPresent() && membershipOpt.get().getTeam().getId().equals(teamId)) {
                isMember = true;
                membership = membershipOpt.get();
                isManager = membership.getRole() == TeamRole.MANAGER;
                isCoManager = membership.getRole() == TeamRole.CO_MANAGER;
                canManage = teamService.canManageTeam(currentUser, team);
                
                // Get pending join requests (only for managers)
                if (canManage) {
                    List<JoinRequest> pendingRequests = teamService.getPendingJoinRequests(team);
                    model.addAttribute("pendingRequests", pendingRequests);
                }
            }
        }
        
        // Get roster
        Map<PlayerPosition, List<TeamMember>> roster = teamService.getTeamRoster(team);
        
        model.addAttribute("team", team);
        model.addAttribute("roster", roster);
        model.addAttribute("isMember", isMember);
        model.addAttribute("membership", membership);
        model.addAttribute("canManage", canManage);
        model.addAttribute("isManager", isManager);
        model.addAttribute("isCoManager", isCoManager);
        
        return Constants.VIEW_MY_TEAM;
    }
    
    @GetMapping("/my-team/create")
    public String showCreateForm(Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute(Constants.SESSION_USER);
        if (currentUser == null) {
            return Constants.REDIRECT_LOGIN;
        }
        
        model.addAttribute("team", new Team());
        model.addAttribute("countries", teamService.getEuropeanCountries());
        model.addAttribute(Constants.ATTR_ACTIVE_PAGE, Constants.VIEW_MY_TEAM);
        return "team-create";
    }
    
    @PostMapping("/my-team/create")
    public String createTeam(@ModelAttribute Team team,
                            @RequestParam(required = false) MultipartFile logo,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        try {
            User currentUser = (User) session.getAttribute(Constants.SESSION_USER);
            if (currentUser == null) {
                return Constants.REDIRECT_LOGIN;
            }
            
            // Check if user is already in a team
            if (teamService.getUserTeamMembership(currentUser).isPresent()) {
                redirectAttributes.addFlashAttribute(Constants.ATTR_ERROR, "You are already in a team");
                return Constants.REDIRECT_MY_TEAM;
            }
            
            teamService.createTeam(team, currentUser, logo);
            redirectAttributes.addFlashAttribute(Constants.ATTR_SUCCESS, "Team created successfully! Waiting for admin approval.");
            return Constants.REDIRECT_MY_TEAM;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(Constants.ATTR_ERROR, e.getMessage());
            return Constants.REDIRECT_MY_TEAM_CREATE;
        }
    }
    
    @GetMapping("/my-team/join")
    public String showJoinPage(@RequestParam(required = false) String search, Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute(Constants.SESSION_USER);
        if (currentUser == null) {
            return Constants.REDIRECT_LOGIN;
        }
        
        List<Team> teams;
        if (search != null && !search.trim().isEmpty()) {
            teams = teamService.searchActiveTeams(search);
        } else {
            teams = teamService.getActiveTeams();
        }
        
        model.addAttribute("teams", teams);
        model.addAttribute("search", search);
        model.addAttribute(Constants.ATTR_ACTIVE_PAGE, Constants.VIEW_MY_TEAM);
        return "team-join";
    }
    
    @PostMapping("/my-team/join/{teamId}")
    public String sendJoinRequest(@PathVariable Long teamId,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        try {
            User currentUser = (User) session.getAttribute(Constants.SESSION_USER);
            if (currentUser == null) {
                return Constants.REDIRECT_LOGIN;
            }
            
            teamService.sendJoinRequest(currentUser, teamId);
            redirectAttributes.addFlashAttribute(Constants.ATTR_SUCCESS, "Join request sent successfully!");
            return Constants.REDIRECT_MY_TEAM;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(Constants.ATTR_ERROR, e.getMessage());
            return Constants.REDIRECT_MY_TEAM_JOIN;
        }
    }
    
    @PostMapping("/my-team/request/cancel/{requestId}")
    public String cancelJoinRequest(@PathVariable Long requestId,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        try {
            User currentUser = (User) session.getAttribute(Constants.SESSION_USER);
            if (currentUser == null) {
                return Constants.REDIRECT_LOGIN;
            }
            
            teamService.cancelJoinRequest(requestId, currentUser);
            redirectAttributes.addFlashAttribute(Constants.ATTR_SUCCESS, "Join request cancelled");
            return Constants.REDIRECT_MY_TEAM;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(Constants.ATTR_ERROR, e.getMessage());
            return Constants.REDIRECT_MY_TEAM;
        }
    }
    
    @PostMapping("/my-team/request/approve/{requestId}")
    public String approveJoinRequest(@PathVariable Long requestId,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes) {
        try {
            User currentUser = (User) session.getAttribute(Constants.SESSION_USER);
            if (currentUser == null) {
                return Constants.REDIRECT_LOGIN;
            }
            
            teamService.approveJoinRequest(requestId, currentUser);
            redirectAttributes.addFlashAttribute(Constants.ATTR_SUCCESS, "Player added to team");
            return Constants.REDIRECT_MY_TEAM;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(Constants.ATTR_ERROR, e.getMessage());
            return Constants.REDIRECT_MY_TEAM;
        }
    }
    
    @PostMapping("/my-team/request/reject/{requestId}")
    public String rejectJoinRequest(@PathVariable Long requestId,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        try {
            User currentUser = (User) session.getAttribute(Constants.SESSION_USER);
            if (currentUser == null) {
                return Constants.REDIRECT_LOGIN;
            }
            
            teamService.rejectJoinRequest(requestId, currentUser);
            redirectAttributes.addFlashAttribute(Constants.ATTR_SUCCESS, "Join request rejected");
            return Constants.REDIRECT_MY_TEAM;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(Constants.ATTR_ERROR, e.getMessage());
            return Constants.REDIRECT_MY_TEAM;
        }
    }
    
    @PostMapping("/my-team/leave")
    public String leaveTeam(HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            User currentUser = (User) session.getAttribute(Constants.SESSION_USER);
            if (currentUser == null) {
                return Constants.REDIRECT_LOGIN;
            }
            
            teamService.leaveTeam(currentUser);
            redirectAttributes.addFlashAttribute(Constants.ATTR_SUCCESS, "You have left the team");
            return Constants.REDIRECT_MY_TEAM;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(Constants.ATTR_ERROR, e.getMessage());
            return Constants.REDIRECT_MY_TEAM;
        }
    }
    
    @PostMapping("/my-team/member/{memberId}/role")
    public String assignRole(@PathVariable Long memberId,
                            @RequestParam TeamRole role,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        try {
            User currentUser = (User) session.getAttribute(Constants.SESSION_USER);
            if (currentUser == null) {
                return Constants.REDIRECT_LOGIN;
            }
            
            teamService.assignRole(memberId, role, currentUser);
            redirectAttributes.addFlashAttribute(Constants.ATTR_SUCCESS, "Role assigned successfully");
            return Constants.REDIRECT_MY_TEAM;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(Constants.ATTR_ERROR, e.getMessage());
            return Constants.REDIRECT_MY_TEAM;
        }
    }
    
    @PostMapping("/my-team/member/{memberId}/remove")
    public String removeMember(@PathVariable Long memberId,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        try {
            User currentUser = (User) session.getAttribute(Constants.SESSION_USER);
            if (currentUser == null) {
                return Constants.REDIRECT_LOGIN;
            }
            
            teamService.removeMember(memberId, currentUser);
            redirectAttributes.addFlashAttribute(Constants.ATTR_SUCCESS, "Player removed from team");
            return Constants.REDIRECT_MY_TEAM;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(Constants.ATTR_ERROR, e.getMessage());
            return Constants.REDIRECT_MY_TEAM;
        }
    }
}
