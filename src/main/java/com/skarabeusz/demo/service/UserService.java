package com.skarabeusz.demo.service;

import com.skarabeusz.demo.model.User;
import com.skarabeusz.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }
    
    public Optional<User> getUserByLogin(String login) {
        return userRepository.findByLogin(login);
    }
    
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    
    public boolean existsByLogin(String login) {
        return userRepository.existsByLogin(login);
    }
    
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
    
    public User registerUser(User user) {
        // Validate that login and email don't already exist
        if (existsByLogin(user.getLogin())) {
            throw new RuntimeException("Login already exists");
        }
        if (existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        // In production, password should be encrypted here
        // user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        return userRepository.save(user);
    }
    
    public User authenticateUser(String loginOrEmail, String password) {
        // Try to find user by login or email
        Optional<User> userOptional = userRepository.findByLogin(loginOrEmail);
        
        if (userOptional.isEmpty()) {
            userOptional = userRepository.findByEmail(loginOrEmail);
        }
        
        // Check if user exists and password matches
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            // In production, use password encoder to compare
            // if (passwordEncoder.matches(password, user.getPassword()))
            if (user.getPassword().equals(password)) {
                return user;
            }
        }
        
        throw new RuntimeException("Invalid username/email or password");
    }
    
    public User updateUser(Long id, User userDetails) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        
        user.setLogin(userDetails.getLogin());
        user.setEmail(userDetails.getEmail());
        user.setTeam(userDetails.getTeam());
        user.setPosition(userDetails.getPosition());
        user.setInGameId(userDetails.getInGameId());
        
        return userRepository.save(user);
    }
    
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}
