package com.skarabeusz.demo.repository;

import com.skarabeusz.demo.model.Team;
import com.skarabeusz.demo.model.TeamStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeamRepository extends JpaRepository<Team, Long> {
    
    // Custom query methods
    List<Team> findByNameContainingIgnoreCase(String name);
    
    List<Team> findAllByOrderByNameAsc();
    
    List<Team> findByStatus(TeamStatus status);
    
    List<Team> findByStatusOrderByNameAsc(TeamStatus status);
    
    List<Team> findByStatusAndNameContainingIgnoreCaseOrderByNameAsc(TeamStatus status, String name);
    
    List<Team> findByNameContainingIgnoreCaseOrAbbreviationContainingIgnoreCaseOrderByNameAsc(String name, String abbreviation);
    
    Optional<Team> findByNameIgnoreCase(String name);
    
    boolean existsByNameIgnoreCase(String name);
}
