package com.skarabeusz.demo.dto;

import com.skarabeusz.demo.model.Competition;
import com.skarabeusz.demo.model.CompetitionSystem;

import java.util.ArrayList;
import java.util.List;

public class CompetitionSystemGroup {
    
    private CompetitionSystem system;
    private List<Competition> competitions = new ArrayList<>();
    
    public CompetitionSystemGroup() {
    }
    
    public CompetitionSystemGroup(CompetitionSystem system) {
        this.system = system;
    }
    
    public CompetitionSystem getSystem() {
        return system;
    }
    
    public void setSystem(CompetitionSystem system) {
        this.system = system;
    }
    
    public List<Competition> getCompetitions() {
        return competitions;
    }
    
    public void setCompetitions(List<Competition> competitions) {
        this.competitions = competitions;
    }
    
    public void addCompetition(Competition competition) {
        this.competitions.add(competition);
    }
}
