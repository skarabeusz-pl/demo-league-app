package com.skarabeusz.demo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String login;
    
    @Column(nullable = false)
    private String password;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    @ManyToOne
    @JoinColumn(name = "team_id")
    private Team team;  // null at first
    
    @Column
    private String position;  // empty at first
    
    @Column(name = "in_game_id")
    private String inGameId;  // empty at first
    
    @Column(name = "shirt_number")
    private Integer shirtNumber = 0;  // default 0
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role = UserRole.REGULAR;  // default role
    
    // Constructors
    public User() {
        this.role = UserRole.REGULAR;
    }
    
    public User(String login, String password, String email) {
        this.login = login;
        this.password = password;
        this.email = email;
        this.role = UserRole.REGULAR;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getLogin() {
        return login;
    }
    
    public void setLogin(String login) {
        this.login = login;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public Team getTeam() {
        return team;
    }
    
    public void setTeam(Team team) {
        this.team = team;
    }
    
    public String getPosition() {
        return position;
    }
    
    public void setPosition(String position) {
        this.position = position;
    }
    
    public String getInGameId() {
        return inGameId;
    }
    
    public void setInGameId(String inGameId) {
        this.inGameId = inGameId;
    }
    
    public UserRole getRole() {
        return role;
    }
    
    public void setRole(UserRole role) {
        this.role = role;
    }
    
    public Integer getShirtNumber() {
        return shirtNumber;
    }
    
    public void setShirtNumber(Integer shirtNumber) {
        this.shirtNumber = shirtNumber;
    }
}
