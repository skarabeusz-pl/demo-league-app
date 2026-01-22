package com.skarabeusz.demo.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "teams")
public class Team {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(name = "logo_url")
    private String logoUrl;
    
    @ManyToMany(mappedBy = "teams")
    private List<Competition> competitions = new ArrayList<>();
    
    // Constructors
    public Team() {
    }
    
    public Team(String name, String logoUrl) {
        this.name = name;
        this.logoUrl = logoUrl;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getLogoUrl() {
        return logoUrl;
    }
    
    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }
    
    public List<Competition> getCompetitions() {
        return competitions;
    }
    
    public void setCompetitions(List<Competition> competitions) {
        this.competitions = competitions;
    }
}
