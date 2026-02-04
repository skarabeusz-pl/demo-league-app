package com.skarabeusz.demo.service;

import com.skarabeusz.demo.exception.FileStorageException;
import com.skarabeusz.demo.model.*;
import com.skarabeusz.demo.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.skarabeusz.demo.util.Constants;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;

@Service
public class TeamService {
    
    private static final Logger logger = LoggerFactory.getLogger(TeamService.class);
    private static final String UPLOAD_DIR = "data/team-logos/";
    private static final long MAX_FILE_SIZE = 4L * 1024 * 1024; // 4MB
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("png", "jpg", "jpeg");
    private static final int MAX_TEAM_SIZE = 30;
    
    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final JoinRequestRepository joinRequestRepository;
    private final RejectedTeamRepository rejectedTeamRepository;
    private final UserRepository userRepository;
    
    public TeamService(TeamRepository teamRepository, TeamMemberRepository teamMemberRepository,
                      JoinRequestRepository joinRequestRepository, RejectedTeamRepository rejectedTeamRepository,
                      UserRepository userRepository) {
        this.teamRepository = teamRepository;
        this.teamMemberRepository = teamMemberRepository;
        this.joinRequestRepository = joinRequestRepository;
        this.rejectedTeamRepository = rejectedTeamRepository;
        this.userRepository = userRepository;
        
        // Create upload directory if it doesn't exist
        try {
            Files.createDirectories(Paths.get(UPLOAD_DIR));
        } catch (IOException e) {
            throw new FileStorageException("Could not create upload directory", e);
        }
    }
    
    // Team creation and management
    
    @Transactional
    public Team createTeam(Team team, User creator, MultipartFile logoFile) throws IOException {
        // Validate team name uniqueness
        if (teamRepository.existsByNameIgnoreCase(team.getName())) {
            throw new IllegalArgumentException("Team with this name already exists");
        }
        
        // Handle logo upload
        if (logoFile != null && !logoFile.isEmpty()) {
            String logoUrl = saveLogo(logoFile);
            team.setLogoUrl(logoUrl);
        }
        
        team.setOwner(creator);
        team.setStatus(TeamStatus.PENDING);
        Team savedTeam = teamRepository.save(team);
        
        // Add creator as manager
        TeamMember manager = new TeamMember(creator, savedTeam, TeamRole.MANAGER);
        teamMemberRepository.save(manager);
        
        return savedTeam;
    }
    
    @Transactional
    public Team updateTeam(Team team, MultipartFile logoFile) throws IOException {
        // Handle logo upload if provided
        if (logoFile != null && !logoFile.isEmpty()) {
            // Delete old logo if exists
            if (team.getLogoUrl() != null) {
                deleteLogo(team.getLogoUrl());
            }
            String logoUrl = saveLogo(logoFile);
            team.setLogoUrl(logoUrl);
        }
        
        return teamRepository.save(team);
    }
    
    @Transactional
    public void deleteTeam(Long teamId) {
        Team team = teamRepository.findById(teamId)
            .orElseThrow(() -> new IllegalArgumentException(Constants.MSG_TEAM_NOT_FOUND));
        
        // Delete logo if exists
        if (team.getLogoUrl() != null) {
            deleteLogo(team.getLogoUrl());
        }
        
        // Remove all members
        teamMemberRepository.deleteByTeam(team);
        
        // Delete all join requests
        joinRequestRepository.deleteByTeam(team);
        
        // Delete team
        teamRepository.delete(team);
    }
    
    @Transactional
    public void approveTeam(Long teamId) {
        setTeamStatus(teamId, TeamStatus.ACTIVE);
    }
    
    @Transactional
    public void rejectTeam(Long teamId, String reason) {
        Team team = teamRepository.findById(teamId)
            .orElseThrow(() -> new IllegalArgumentException(Constants.MSG_TEAM_NOT_FOUND));
        
        // Create rejected team record
        RejectedTeam rejectedTeam = new RejectedTeam(team, reason);
        rejectedTeamRepository.save(rejectedTeam);
        
        // Note: deleteTeam is called through service proxy for proper transaction handling
        // Deleting inline to avoid transactional method call via this
        Team teamToDelete = teamRepository.findById(teamId)
            .orElseThrow(() -> new IllegalArgumentException(Constants.MSG_TEAM_NOT_FOUND));
        
        // Delete logo if exists
        if (teamToDelete.getLogoUrl() != null) {
            deleteLogo(teamToDelete.getLogoUrl());
        }
        
        // Remove all members
        teamMemberRepository.deleteByTeam(teamToDelete);
        
        // Delete all join requests
        joinRequestRepository.deleteByTeam(teamToDelete);
        
        // Delete team
        teamRepository.delete(teamToDelete);
    }
    
    @Transactional
    public void banTeam(Long teamId) {
        Team team = teamRepository.findById(teamId)
            .orElseThrow(() -> new IllegalArgumentException(Constants.MSG_TEAM_NOT_FOUND));
        team.setStatus(TeamStatus.BANNED);
        teamRepository.save(team);
        
        // Remove all members
        teamMemberRepository.deleteByTeam(team);
    }
    
    @Transactional
    public void unbanTeam(Long teamId) {
        setTeamStatus(teamId, TeamStatus.ACTIVE);
    }
    
    // Helper method to avoid code duplication between approveTeam and unbanTeam
    private void setTeamStatus(Long teamId, TeamStatus status) {
        Team team = teamRepository.findById(teamId)
            .orElseThrow(() -> new IllegalArgumentException(Constants.MSG_TEAM_NOT_FOUND));
        team.setStatus(status);
        teamRepository.save(team);
    }
    
    @Transactional
    public void makeRejectedTeamActive(Long rejectedTeamId) {
        RejectedTeam rejectedTeam = rejectedTeamRepository.findById(rejectedTeamId)
            .orElseThrow(() -> new IllegalArgumentException("Rejected team not found"));
        
        // Create new active team from rejected team data
        Team team = new Team();
        team.setName(rejectedTeam.getName());
        team.setAbbreviation(rejectedTeam.getAbbreviation());
        team.setLogoUrl(rejectedTeam.getLogoUrl());
        team.setCountry(rejectedTeam.getCountry());
        team.setTwitterUrl(rejectedTeam.getTwitterUrl());
        team.setFacebookUrl(rejectedTeam.getFacebookUrl());
        team.setTwitchUrl(rejectedTeam.getTwitchUrl());
        team.setYoutubeUrl(rejectedTeam.getYoutubeUrl());
        team.setTiktokUrl(rejectedTeam.getTiktokUrl());
        team.setInstagramUrl(rejectedTeam.getInstagramUrl());
        team.setOwner(rejectedTeam.getRequestedBy());
        team.setStatus(TeamStatus.ACTIVE);
        
        teamRepository.save(team);
        
        // Delete rejected team record
        rejectedTeamRepository.delete(rejectedTeam);
    }
    
    // Team membership management
    
    @Transactional
    public JoinRequest sendJoinRequest(User user, Long teamId) {
        Team team = teamRepository.findById(teamId)
            .orElseThrow(() -> new IllegalArgumentException(Constants.MSG_TEAM_NOT_FOUND));
        
        // Check if user already has a pending request
        if (joinRequestRepository.existsByUserAndStatus(user, JoinRequestStatus.PENDING)) {
            throw new IllegalArgumentException("You already have a pending join request");
        }
        
        // Check if user is already in a team
        if (teamMemberRepository.existsByUser(user)) {
            throw new IllegalArgumentException("You are already in a team");
        }
        
        // Check if team is full
        long memberCount = teamMemberRepository.countByTeam(team);
        if (memberCount >= MAX_TEAM_SIZE) {
            throw new IllegalArgumentException("Team is full (max " + MAX_TEAM_SIZE + " players)");
        }
        
        JoinRequest request = new JoinRequest(user, team);
        return joinRequestRepository.save(request);
    }
    
    @Transactional
    public void cancelJoinRequest(Long requestId, User user) {
        JoinRequest request = joinRequestRepository.findById(requestId)
            .orElseThrow(() -> new IllegalArgumentException(Constants.MSG_JOIN_REQUEST_NOT_FOUND));
        
        if (!request.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("You can only cancel your own requests");
        }
        
        request.setStatus(JoinRequestStatus.CANCELLED);
        joinRequestRepository.save(request);
    }
    
    @Transactional
    public void approveJoinRequest(Long requestId, User approver) {
        JoinRequest request = joinRequestRepository.findById(requestId)
            .orElseThrow(() -> new IllegalArgumentException(Constants.MSG_JOIN_REQUEST_NOT_FOUND));
        
        // Check if approver has permission
        TeamMember approverMember = teamMemberRepository.findByUserAndTeam(approver, request.getTeam())
            .orElseThrow(() -> new IllegalArgumentException(Constants.MSG_NOT_MEMBER));
        
        if (!hasManagementRole(approverMember.getRole())) {
            throw new IllegalArgumentException("You don't have permission to approve join requests");
        }
        
        // Check if team is full
        long memberCount = teamMemberRepository.countByTeam(request.getTeam());
        if (memberCount >= MAX_TEAM_SIZE) {
            throw new IllegalArgumentException("Team is full (max " + MAX_TEAM_SIZE + " players)");
        }
        
        // Add user to team
        TeamMember newMember = new TeamMember(request.getUser(), request.getTeam(), TeamRole.PLAYER);
        teamMemberRepository.save(newMember);
        
        // Update request status
        request.setStatus(JoinRequestStatus.ACCEPTED);
        joinRequestRepository.save(request);
    }
    
    @Transactional
    public void rejectJoinRequest(Long requestId, User rejector) {
        JoinRequest request = joinRequestRepository.findById(requestId)
            .orElseThrow(() -> new IllegalArgumentException(Constants.MSG_JOIN_REQUEST_NOT_FOUND));
        
        // Check if rejector has permission
        TeamMember rejectorMember = teamMemberRepository.findByUserAndTeam(rejector, request.getTeam())
            .orElseThrow(() -> new IllegalArgumentException(Constants.MSG_NOT_MEMBER));
        
        if (!hasManagementRole(rejectorMember.getRole())) {
            throw new IllegalArgumentException("You don't have permission to reject join requests");
        }
        
        request.setStatus(JoinRequestStatus.REJECTED);
        joinRequestRepository.save(request);
    }
    
    @Transactional
    public void leaveTeam(User user) {
        TeamMember member = teamMemberRepository.findByUser(user)
            .orElseThrow(() -> new IllegalArgumentException("You are not in a team"));
        
        // If user is manager, check if team is empty
        if (member.getRole() == TeamRole.MANAGER) {
            long memberCount = teamMemberRepository.countByTeam(member.getTeam());
            if (memberCount > 1) {
                throw new IllegalArgumentException("Manager cannot leave team while it has members. Please remove all members first.");
            }
            
            // Archive the team
            Team team = member.getTeam();
            team.setOwner(null);
            team.setStatus(TeamStatus.ARCHIVED);
            teamRepository.save(team);
        }
        
        teamMemberRepository.delete(member);
    }
    
    @Transactional
    public void assignRole(Long memberId, TeamRole newRole, User manager) {
        TeamMember member = teamMemberRepository.findById(memberId)
            .orElseThrow(() -> new IllegalArgumentException("Team member not found"));
        
        // Check if manager has permission (must be manager or co-manager)
        TeamMember managerMember = teamMemberRepository.findByUserAndTeam(manager, member.getTeam())
            .orElseThrow(() -> new IllegalArgumentException(Constants.MSG_NOT_MEMBER));
        
        TeamRole managerRole = managerMember.getRole();
        
        // Only MANAGER and CO_MANAGER can assign roles
        if (managerRole != TeamRole.MANAGER && managerRole != TeamRole.CO_MANAGER) {
            throw new IllegalArgumentException("Only managers and co-managers can assign roles");
        }
        
        // CO_MANAGER can only assign ASSISTANT and PLAYER roles, not CO_MANAGER
        if (managerRole == TeamRole.CO_MANAGER && newRole == TeamRole.CO_MANAGER) {
            throw new IllegalArgumentException("Co-managers cannot assign the co-manager role");
        }
        
        // Validate role limits
        if (newRole == TeamRole.CO_MANAGER) {
            long coManagerCount = teamMemberRepository.countByTeamAndRole(member.getTeam(), TeamRole.CO_MANAGER);
            if (coManagerCount >= 1 && member.getRole() != TeamRole.CO_MANAGER) {
                throw new IllegalArgumentException("Team can only have 1 co-manager");
            }
        } else if (newRole == TeamRole.ASSISTANT) {
            long assistantCount = teamMemberRepository.countByTeamAndRole(member.getTeam(), TeamRole.ASSISTANT);
            if (assistantCount >= 3 && member.getRole() != TeamRole.ASSISTANT) {
                throw new IllegalArgumentException("Team can only have 3 assistants");
            }
        }
        
        member.setRole(newRole);
        teamMemberRepository.save(member);
    }
    
    @Transactional
    public void removeMember(Long memberId, User manager) {
        TeamMember member = teamMemberRepository.findById(memberId)
            .orElseThrow(() -> new IllegalArgumentException("Team member not found"));
        
        // Check if manager has permission
        TeamMember managerMember = teamMemberRepository.findByUserAndTeam(manager, member.getTeam())
            .orElseThrow(() -> new IllegalArgumentException(Constants.MSG_NOT_MEMBER));
        
        TeamRole managerRole = managerMember.getRole();
        
        // Only MANAGER and CO_MANAGER can remove members
        if (!hasManagementRole(managerRole)) {
            throw new IllegalArgumentException("Only managers and co-managers can remove team members");
        }
        
        // Cannot remove the team manager
        if (member.getRole() == TeamRole.MANAGER) {
            throw new IllegalArgumentException("Cannot remove the team manager");
        }
        
        // CO_MANAGER cannot remove another CO_MANAGER
        if (managerRole == TeamRole.CO_MANAGER && member.getRole() == TeamRole.CO_MANAGER) {
            throw new IllegalArgumentException("Co-managers cannot remove other co-managers");
        }
        
        teamMemberRepository.delete(member);
    }
    
    @Transactional
    public void transferOwnership(Long teamId, Long newOwnerId) {
        Team team = teamRepository.findById(teamId)
            .orElseThrow(() -> new IllegalArgumentException(Constants.MSG_TEAM_NOT_FOUND));
        
        User newOwner = userRepository.findById(newOwnerId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        // Check if new owner is already a member of the team
        Optional<TeamMember> newOwnerMemberOpt = teamMemberRepository.findByUserAndTeam(newOwner, team);
        
        if (newOwnerMemberOpt.isPresent()) {
            // Already a member, just update their role
            TeamMember newOwnerMember = newOwnerMemberOpt.get();
            
            // Find old manager and demote them
            TeamMember oldManager = teamMemberRepository.findByTeamAndRole(team, TeamRole.MANAGER).stream().findFirst().orElse(null);
            if (oldManager != null && !oldManager.getId().equals(newOwnerMember.getId())) {
                oldManager.setRole(TeamRole.PLAYER);
                teamMemberRepository.save(oldManager);
            }
            
            newOwnerMember.setRole(TeamRole.MANAGER);
            teamMemberRepository.save(newOwnerMember);
        } else {
            // Not a member yet, add them as manager
            // First, demote old manager if exists
            TeamMember oldManager = teamMemberRepository.findByTeamAndRole(team, TeamRole.MANAGER).stream().findFirst().orElse(null);
            if (oldManager != null) {
                oldManager.setRole(TeamRole.PLAYER);
                teamMemberRepository.save(oldManager);
            }
            
            // Add new owner as manager
            TeamMember newMember = new TeamMember(newOwner, team, TeamRole.MANAGER);
            teamMemberRepository.save(newMember);
        }
        
        // Update team owner
        team.setOwner(newOwner);
        team.setStatus(TeamStatus.ACTIVE); // Unarchive if archived
        teamRepository.save(team);
    }
    
    // Query methods
    
    public Optional<Team> getTeamById(Long id) {
        return teamRepository.findById(id);
    }
    
    public List<Team> getAllTeams() {
        return teamRepository.findAll();
    }
    
    public List<Team> getActiveTeams() {
        return teamRepository.findByStatusOrderByNameAsc(TeamStatus.ACTIVE);
    }
    
    public List<Team> getPendingTeams() {
        return teamRepository.findByStatusOrderByNameAsc(TeamStatus.PENDING);
    }
    
    public List<Team> getBannedTeams() {
        return teamRepository.findByStatusOrderByNameAsc(TeamStatus.BANNED);
    }
    
    public List<Team> getArchivedTeams() {
        return teamRepository.findByStatusOrderByNameAsc(TeamStatus.ARCHIVED);
    }
    
    public List<Team> searchActiveTeams(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getActiveTeams();
        }
        return teamRepository.findByStatusAndNameContainingIgnoreCaseOrderByNameAsc(TeamStatus.ACTIVE, query);
    }
    
    public List<RejectedTeam> getRejectedTeams() {
        return rejectedTeamRepository.findAllByOrderByRejectedAtDesc();
    }
    
    public Optional<TeamMember> getUserTeamMembership(User user) {
        return teamMemberRepository.findByUser(user);
    }
    
    public List<TeamMember> getTeamMembers(Team team) {
        return teamMemberRepository.findByTeamOrderByUserLoginAsc(team);
    }
    
    public Map<PlayerPosition, List<TeamMember>> getTeamRoster(Team team) {
        List<TeamMember> members = teamMemberRepository.findByTeamOrderByUserLoginAsc(team);
        
        Map<PlayerPosition, List<TeamMember>> roster = new LinkedHashMap<>();
        roster.put(PlayerPosition.GOALKEEPER, new ArrayList<>());
        roster.put(PlayerPosition.DEFENDER, new ArrayList<>());
        roster.put(PlayerPosition.MIDFIELDER, new ArrayList<>());
        roster.put(PlayerPosition.STRIKER, new ArrayList<>());
        roster.put(PlayerPosition.UNDEFINED, new ArrayList<>());
        
        for (TeamMember member : members) {
            PlayerPosition position = member.getUser().getPosition();
            if (position == null) {
                position = PlayerPosition.UNDEFINED;
            }
            roster.get(position).add(member);
        }
        
        // Sort members alphabetically within each position
        roster.values().forEach(list -> 
            list.sort(Comparator.comparing(m -> m.getUser().getLogin()))
        );
        
        return roster;
    }
    
    public List<JoinRequest> getPendingJoinRequests(Team team) {
        return joinRequestRepository.findByTeamAndStatusOrderByCreatedAtAsc(team, JoinRequestStatus.PENDING);
    }
    
    public Optional<JoinRequest> getUserPendingRequest(User user) {
        return joinRequestRepository.findByUserAndStatus(user, JoinRequestStatus.PENDING);
    }
    
    public boolean canManageTeam(User user, Team team) {
        Optional<TeamMember> memberOpt = teamMemberRepository.findByUserAndTeam(user, team);
        return memberOpt.isPresent() && hasManagementRole(memberOpt.get().getRole());
    }
    
    // Helper methods
    
    private boolean hasManagementRole(TeamRole role) {
        return role == TeamRole.MANAGER || role == TeamRole.CO_MANAGER || role == TeamRole.ASSISTANT;
    }
    
    private String saveLogo(MultipartFile file) throws IOException {
        // Validate file size
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IOException("File size exceeds maximum allowed size of " + Constants.FILE_SIZE_DISPLAY);
        }
        
        // Validate file extension
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new IOException("Invalid file");
        }
        
        String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IOException("Only PNG and JPG/JPEG files are allowed");
        }
        
        // Generate unique filename
        String filename = UUID.randomUUID().toString() + "." + extension;
        Path filePath = Paths.get(UPLOAD_DIR + filename);
        
        // Save file
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        
        return "/team-logos/" + filename;
    }
    
    private void deleteLogo(String logoUrl) {
        try {
            String filename = logoUrl.substring(logoUrl.lastIndexOf("/") + 1);
            Path filePath = Paths.get(UPLOAD_DIR + filename);
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            // Log error but don't throw - logo deletion is not critical
            logger.error("Failed to delete logo: {}", e.getMessage(), e);
        }
    }
    
    public List<String> getEuropeanCountries() {
        return Arrays.asList(
            "Albania", "Andorra", "Armenia", "Austria", "Azerbaijan",
            "Belarus", "Belgium", "Bosnia and Herzegovina", "Bulgaria",
            "Croatia", "Cyprus", "Czech Republic", "Denmark",
            "Estonia", "Finland", "France", "Georgia", "Germany",
            "Greece", "Hungary", "Iceland", "Ireland", "Italy",
            "Kazakhstan", "Kosovo", "Latvia", "Liechtenstein", "Lithuania",
            "Luxembourg", "Malta", "Moldova", "Monaco", "Montenegro",
            "Netherlands", "North Macedonia", "Norway", "Poland", "Portugal",
            "Romania", "Russia", "San Marino", "Serbia", "Slovakia",
            "Slovenia", "Spain", "Sweden", "Switzerland", "Turkey",
            "Ukraine", "United Kingdom", "Vatican City"
        );
    }
    
    public List<Team> searchTeams(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllTeams();
        }
        return teamRepository.findByNameContainingIgnoreCaseOrAbbreviationContainingIgnoreCaseOrderByNameAsc(query, query);
    }
}
