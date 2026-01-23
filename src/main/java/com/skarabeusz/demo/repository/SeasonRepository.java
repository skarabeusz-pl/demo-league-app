package com.skarabeusz.demo.repository;

import com.skarabeusz.demo.model.Competition;
import com.skarabeusz.demo.model.Season;
import com.skarabeusz.demo.model.SeasonStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SeasonRepository extends JpaRepository<Season, Long> {
    
    List<Season> findByCompetition(Competition competition);
    
    List<Season> findByCompetitionOrderBySeasonNumberDesc(Competition competition);
    
    Optional<Season> findByCompetitionAndSeasonNumber(Competition competition, Integer seasonNumber);
    
    List<Season> findByStatus(SeasonStatus status);
    
    Optional<Season> findFirstByCompetitionAndStatusOrderBySeasonNumberDesc(Competition competition, SeasonStatus status);
}
