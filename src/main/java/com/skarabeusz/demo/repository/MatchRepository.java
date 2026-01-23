package com.skarabeusz.demo.repository;

import com.skarabeusz.demo.model.Division;
import com.skarabeusz.demo.model.Match;
import com.skarabeusz.demo.model.MatchStatus;
import com.skarabeusz.demo.model.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MatchRepository extends JpaRepository<Match, Long> {
    
    List<Match> findByDivision(Division division);
    
    List<Match> findByDivisionOrderByMatchDayAsc(Division division);
    
    List<Match> findByHomeTeamOrAwayTeam(Team homeTeam, Team awayTeam);
    
    List<Match> findByStatus(MatchStatus status);
    
    List<Match> findByDivisionAndMatchDay(Division division, Integer matchDay);
}
