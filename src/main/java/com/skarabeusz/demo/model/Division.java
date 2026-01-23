package com.skarabeusz.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "divisions")
public class Division {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "season_id", nullable = false)
    private Season season;
    
    @Column(nullable = false)
    private Integer divisionNumber; // 1, 2, 3, etc. (1 is highest tier)
    
    @Column(nullable = false)
    private String name; // Default: "Division 1", "Division 2", can be customized
    
    private String shortName; // e.g., "D1", "D2"
    
    @Column(nullable = false)
    private Integer maxTeams; // Maximum number of teams in this division
    
    @Column(nullable = false)
    private Integer teamsPromoted = 0; // Number of teams promoted to higher division
    
    @Column(nullable = false)
    private Integer teamsRelegated = 0; // Number of teams relegated to lower division
    
    @ManyToMany
    @JoinTable(
        name = "division_teams",
        joinColumns = @JoinColumn(name = "division_id"),
        inverseJoinColumns = @JoinColumn(name = "team_id")
    )
    private List<Team> teams = new ArrayList<>();
    
    @OneToMany(mappedBy = "division", cascade = CascadeType.ALL)
    private List<Match> matches = new ArrayList<>();
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // Constructors
    public Division() {}
    
    public Division(Season season, Integer divisionNumber, String name, Integer maxTeams) {
        this.season = season;
        this.divisionNumber = divisionNumber;
        this.name = name;
        this.maxTeams = maxTeams;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Season getSeason() {
        return season;
    }
    
    public void setSeason(Season season) {
        this.season = season;
    }
    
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
    
    public List<Team> getTeams() {
        return teams;
    }
    
    public void setTeams(List<Team> teams) {
        this.teams = teams;
    }
    
    public List<Match> getMatches() {
        return matches;
    }
    
    public void setMatches(List<Match> matches) {
        this.matches = matches;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
