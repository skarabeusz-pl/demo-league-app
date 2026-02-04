package com.skarabeusz.demo.repository;

import com.skarabeusz.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    // Custom query methods
    Optional<User> findByLogin(String login);
    
    Optional<User> findByEmail(String email);
    
    boolean existsByLogin(String login);
    
    boolean existsByEmail(String email);
    
    List<User> findByLoginContainingIgnoreCaseOrEmailContainingIgnoreCaseOrderByLoginAsc(String login, String email);
}
