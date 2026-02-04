package com.skarabeusz.demo.repository;

import com.skarabeusz.demo.model.Team;
import com.skarabeusz.demo.model.TeamMember;
import com.skarabeusz.demo.model.TeamRole;
import com.skarabeusz.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@SuppressWarnings("java:S1128") // False positive: imports are used in JPA method signatures
public interface TeamMemberRepository extends JpaRepository<TeamMember, Long> {
    
    List<TeamMember> findByTeam(Team team);
    
    List<TeamMember> findByTeamOrderByUserLoginAsc(Team team);
    
    Optional<TeamMember> findByUserAndTeam(User user, Team team);
    
    Optional<TeamMember> findByUser(User user);
    
    boolean existsByUser(User user);
    
    List<TeamMember> findByTeamAndRole(Team team, TeamRole role);
    
    @Query("SELECT COUNT(tm) FROM TeamMember tm WHERE tm.team = :team")
    long countByTeam(Team team);
    
    @Query("SELECT COUNT(tm) FROM TeamMember tm WHERE tm.team = :team AND tm.role = :role")
    long countByTeamAndRole(Team team, TeamRole role);
    
    void deleteByUser(User user);
    
    void deleteByTeam(Team team);
}
