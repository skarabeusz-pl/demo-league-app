package com.skarabeusz.demo.repository;

import com.skarabeusz.demo.model.Division;
import com.skarabeusz.demo.model.Season;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DivisionRepository extends JpaRepository<Division, Long> {
    
    List<Division> findBySeason(Season season);
    
    List<Division> findBySeasonOrderByDivisionNumberAsc(Season season);
    
    Optional<Division> findBySeasonAndDivisionNumber(Season season, Integer divisionNumber);
}
