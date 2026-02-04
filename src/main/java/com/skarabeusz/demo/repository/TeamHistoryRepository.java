package com.skarabeusz.demo.repository;

import com.skarabeusz.demo.model.TeamHistory;
import com.skarabeusz.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TeamHistoryRepository extends JpaRepository<TeamHistory, Long> {
    
    /**
     * Find all team history records for a user, ordered by join date (latest first)
     */
    List<TeamHistory> findByUserOrderByJoinedAtDesc(User user);
    
    /**
     * Find all team history records for a user where they left the team
     */
    List<TeamHistory> findByUserAndLeftAtIsNotNullOrderByLeftAtDesc(User user);
}
