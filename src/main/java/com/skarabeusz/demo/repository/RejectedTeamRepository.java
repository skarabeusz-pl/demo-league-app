package com.skarabeusz.demo.repository;

import com.skarabeusz.demo.model.RejectedTeam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@SuppressWarnings("java:S1220") // False positive: file is in named package
public interface RejectedTeamRepository extends JpaRepository<RejectedTeam, Long> {
    
    List<RejectedTeam> findAllByOrderByRejectedAtDesc();
    
    List<RejectedTeam> findByNameContainingIgnoreCaseOrderByRejectedAtDesc(String name);
}
