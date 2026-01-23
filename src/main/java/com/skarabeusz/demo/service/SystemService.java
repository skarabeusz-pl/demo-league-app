package com.skarabeusz.demo.service;

import com.skarabeusz.demo.model.CompetitionSystem;
import com.skarabeusz.demo.model.User;
import com.skarabeusz.demo.repository.SystemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class SystemService {
    
    private final SystemRepository systemRepository;
    
    public SystemService(SystemRepository systemRepository) {
        this.systemRepository = systemRepository;
    }
    
    public List<CompetitionSystem> getAllSystems() {
        return systemRepository.findAll();
    }
    
    public Optional<CompetitionSystem> getSystemById(Long id) {
        return systemRepository.findById(id);
    }
    
    public Optional<CompetitionSystem> getSystemByAbbreviation(String abbreviation) {
        return systemRepository.findByAbbreviation(abbreviation);
    }
    
    public List<CompetitionSystem> getSystemsByOwner(User owner) {
        return systemRepository.findByOwner(owner);
    }
    
    public List<CompetitionSystem> searchSystemsByName(String name) {
        return systemRepository.findByNameContainingIgnoreCase(name);
    }
    
    @Transactional
    public CompetitionSystem createSystem(String name, String abbreviation, User owner, String logoUrl) {
        // Check if abbreviation is unique
        if (systemRepository.findByAbbreviation(abbreviation).isPresent()) {
            throw new IllegalArgumentException("System with abbreviation '" + abbreviation + "' already exists");
        }
        
        CompetitionSystem system = new CompetitionSystem(name, abbreviation, owner);
        system.setLogoUrl(logoUrl);
        return systemRepository.save(system);
    }
    
    @Transactional
    public CompetitionSystem updateSystem(Long id, String name, String abbreviation, User owner, String logoUrl) {
        CompetitionSystem system = systemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("System not found with id: " + id));
        
        // Check if abbreviation is unique (if changed)
        if (!system.getAbbreviation().equals(abbreviation) && systemRepository.findByAbbreviation(abbreviation).isPresent()) {
            throw new IllegalArgumentException("System with abbreviation '" + abbreviation + "' already exists");
        }
        
        system.setName(name);
        system.setAbbreviation(abbreviation);
        system.setOwner(owner);
        system.setLogoUrl(logoUrl);
        
        return systemRepository.save(system);
    }
    
    @Transactional
    public void deleteSystem(Long id) {
        systemRepository.deleteById(id);
    }
}
