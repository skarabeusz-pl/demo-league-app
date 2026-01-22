package com.skarabeusz.demo.repository;

import com.skarabeusz.demo.model.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TeamRepository extends JpaRepository<Team, Long> {
    
    // Custom query methods
    List<Team> findByNameContainingIgnoreCase(String name);
    
    List<Team> findAllByOrderByNameAsc();
}
