package com.skarabeusz.demo.repository;

import com.skarabeusz.demo.model.RegistrationStatus;
import com.skarabeusz.demo.model.Season;
import com.skarabeusz.demo.model.Team;
import com.skarabeusz.demo.model.TeamRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeamRegistrationRepository extends JpaRepository<TeamRegistration, Long> {
    
    List<TeamRegistration> findBySeason(Season season);
    
    List<TeamRegistration> findBySeasonAndStatus(Season season, RegistrationStatus status);
    
    Optional<TeamRegistration> findBySeasonAndTeam(Season season, Team team);
    
    List<TeamRegistration> findByTeam(Team team);
    
    boolean existsBySeasonAndTeam(Season season, Team team);
}
