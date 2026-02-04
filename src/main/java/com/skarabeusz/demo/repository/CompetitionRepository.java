package com.skarabeusz.demo.repository;

import com.skarabeusz.demo.model.Competition;
import com.skarabeusz.demo.model.CompetitionType;
import com.skarabeusz.demo.model.CompetitionSystem;
import com.skarabeusz.demo.model.SeasonStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompetitionRepository extends JpaRepository<Competition, Long> {
    
    // Custom query methods
    List<Competition> findBySystem(CompetitionSystem system);
    
    List<Competition> findByType(CompetitionType type);
    
    List<Competition> findByNameContainingIgnoreCase(String name);
    
    List<Competition> findAllByOrderByNameAsc();
    
    @Query("SELECT DISTINCT c FROM Competition c JOIN FETCH c.system JOIN c.seasons s WHERE s.status IN :statuses")
    List<Competition> findCompetitionsWithSeasonStatusIn(List<SeasonStatus> statuses);
}
