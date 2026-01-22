package com.skarabeusz.demo.repository;

import com.skarabeusz.demo.model.Competition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompetitionRepository extends JpaRepository<Competition, Long> {
    
    // Custom query methods
    List<Competition> findByType(String type);
    
    List<Competition> findByNameContainingIgnoreCase(String name);
    
    List<Competition> findAllByOrderByNameAsc();
}
