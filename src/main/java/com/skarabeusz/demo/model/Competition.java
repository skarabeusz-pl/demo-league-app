package com.skarabeusz.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "competitions")
public class Competition {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "system_id", nullable = false)
    private CompetitionSystem system;
    
    @Column(nullable = false)
    private String name;
    
    private String shortName;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CompetitionType type;  // LEAGUE, LADDER, TOURNAMENT
    
    @Column(name = "logo_url")
    private String logoUrl;
    
    @OneToMany(mappedBy = "competition", cascade = CascadeType.ALL)
    private List<Season> seasons = new ArrayList<>();
    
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
    public Competition() {
    }
    
    public Competition(CompetitionSystem system, String name, CompetitionType type) {
        this.system = system;
        this.name = name;
        this.type = type;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public CompetitionSystem getSystem() {
        return system;
    }
    
    public void setSystem(CompetitionSystem system) {
        this.system = system;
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
    
    public CompetitionType getType() {
        return type;
    }
    
    public void setType(CompetitionType type) {
        this.type = type;
    }
    
    public String getLogoUrl() {
        return logoUrl;
    }
    
    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }
    
    public List<Season> getSeasons() {
        return seasons;
    }
    
    public void setSeasons(List<Season> seasons) {
        this.seasons = seasons;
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
