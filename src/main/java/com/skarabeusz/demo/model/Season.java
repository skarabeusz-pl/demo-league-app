package com.skarabeusz.demo.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "seasons")
public class Season {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "competition_id", nullable = false)
    private Competition competition;
    
    @Column(nullable = false)
    private Integer seasonNumber; // 1, 2, 3, etc.
    
    @Column(nullable = false)
    private String name; // e.g., "Season 1", "Season 2024/2025"
    
    private String shortName; // e.g., "S1", "24/25"
    
    @Column(nullable = false)
    private LocalDate startDate;
    
    @Column(nullable = false)
    private LocalDate endDate;
    
    @Column(nullable = false)
    private LocalDate registrationStartDate;
    
    @Column(nullable = false)
    private LocalDate registrationEndDate;
    
    @Column(nullable = false)
    private Integer matchesPerOpponent = 2; // Default: home and away
    
    @Column(nullable = false)
    private Boolean isOpen = true; // Open registration or invitation only
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SeasonStatus status = SeasonStatus.DRAFT;
    
    @OneToMany(mappedBy = "season", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Division> divisions = new ArrayList<>();
    
    @OneToMany(mappedBy = "season", cascade = CascadeType.ALL)
    private List<TeamRegistration> registrations = new ArrayList<>();
    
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
    public Season() {}
    
    public Season(Competition competition, Integer seasonNumber, String name) {
        this.competition = competition;
        this.seasonNumber = seasonNumber;
        this.name = name;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Competition getCompetition() {
        return competition;
    }
    
    public void setCompetition(Competition competition) {
        this.competition = competition;
    }
    
    public Integer getSeasonNumber() {
        return seasonNumber;
    }
    
    public void setSeasonNumber(Integer seasonNumber) {
        this.seasonNumber = seasonNumber;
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
    
    public LocalDate getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    
    public LocalDate getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
    
    public LocalDate getRegistrationStartDate() {
        return registrationStartDate;
    }
    
    public void setRegistrationStartDate(LocalDate registrationStartDate) {
        this.registrationStartDate = registrationStartDate;
    }
    
    public LocalDate getRegistrationEndDate() {
        return registrationEndDate;
    }
    
    public void setRegistrationEndDate(LocalDate registrationEndDate) {
        this.registrationEndDate = registrationEndDate;
    }
    
    public Integer getMatchesPerOpponent() {
        return matchesPerOpponent;
    }
    
    public void setMatchesPerOpponent(Integer matchesPerOpponent) {
        this.matchesPerOpponent = matchesPerOpponent;
    }
    
    public Boolean getIsOpen() {
        return isOpen;
    }
    
    public void setIsOpen(Boolean isOpen) {
        this.isOpen = isOpen;
    }
    
    public SeasonStatus getStatus() {
        return status;
    }
    
    public void setStatus(SeasonStatus status) {
        this.status = status;
    }
    
    public List<Division> getDivisions() {
        return divisions;
    }
    
    public void setDivisions(List<Division> divisions) {
        this.divisions = divisions;
    }
    
    public List<TeamRegistration> getRegistrations() {
        return registrations;
    }
    
    public void setRegistrations(List<TeamRegistration> registrations) {
        this.registrations = registrations;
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
