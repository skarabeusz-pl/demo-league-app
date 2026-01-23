package com.skarabeusz.demo.repository;

import com.skarabeusz.demo.model.CompetitionSystem;
import com.skarabeusz.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SystemRepository extends JpaRepository<CompetitionSystem, Long> {
    
    Optional<CompetitionSystem> findByAbbreviation(String abbreviation);
    
    List<CompetitionSystem> findByOwner(User owner);
    
    List<CompetitionSystem> findByNameContainingIgnoreCase(String name);
}
