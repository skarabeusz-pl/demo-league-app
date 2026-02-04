package com.skarabeusz.demo.repository;

import com.skarabeusz.demo.model.JoinRequest;
import com.skarabeusz.demo.model.JoinRequestStatus;
import com.skarabeusz.demo.model.Team;
import com.skarabeusz.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@SuppressWarnings("java:S1128") // False positive: JoinRequest is used in JpaRepository generic
public interface JoinRequestRepository extends JpaRepository<JoinRequest, Long> {
    
    List<JoinRequest> findByTeamAndStatus(Team team, JoinRequestStatus status);
    
    List<JoinRequest> findByTeamAndStatusOrderByCreatedAtAsc(Team team, JoinRequestStatus status);
    
    Optional<JoinRequest> findByUserAndStatus(User user, JoinRequestStatus status);
    
    Optional<JoinRequest> findByUserAndTeamAndStatus(User user, Team team, JoinRequestStatus status);
    
    boolean existsByUserAndStatus(User user, JoinRequestStatus status);
    
    void deleteByUser(User user);
    
    void deleteByTeam(Team team);
}
