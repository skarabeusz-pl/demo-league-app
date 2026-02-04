package com.skarabeusz.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "rejected_teams")
public class RejectedTeam {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(length = 3)
    private String abbreviation;
    
    @Column(name = "logo_url")
    private String logoUrl;
    
    @Column
    private String country;
    
    @Column(name = "twitter_url")
    private String twitterUrl;
    
    @Column(name = "facebook_url")
    private String facebookUrl;
    
    @Column(name = "twitch_url")
    private String twitchUrl;
    
    @Column(name = "youtube_url")
    private String youtubeUrl;
    
    @Column(name = "tiktok_url")
    private String tiktokUrl;
    
    @Column(name = "instagram_url")
    private String instagramUrl;
    
    @ManyToOne
    @JoinColumn(name = "requested_by_user_id")
    private User requestedBy;
    
    @Column(name = "rejected_at")
    private LocalDateTime rejectedAt;
    
    @Column(name = "rejection_reason")
    private String rejectionReason;
    
    // Constructors
    public RejectedTeam() {
        this.rejectedAt = LocalDateTime.now();
    }
    
    public RejectedTeam(Team team, String rejectionReason) {
        this();
        this.name = team.getName();
        this.abbreviation = team.getAbbreviation();
        this.logoUrl = team.getLogoUrl();
        this.country = team.getCountry();
        this.twitterUrl = team.getTwitterUrl();
        this.facebookUrl = team.getFacebookUrl();
        this.twitchUrl = team.getTwitchUrl();
        this.youtubeUrl = team.getYoutubeUrl();
        this.tiktokUrl = team.getTiktokUrl();
        this.instagramUrl = team.getInstagramUrl();
        this.requestedBy = team.getOwner();
        this.rejectionReason = rejectionReason;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getAbbreviation() {
        return abbreviation;
    }
    
    public void setAbbreviation(String abbreviation) {
        this.abbreviation = abbreviation;
    }
    
    public String getLogoUrl() {
        return logoUrl;
    }
    
    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }
    
    public String getCountry() {
        return country;
    }
    
    public void setCountry(String country) {
        this.country = country;
    }
    
    public String getTwitterUrl() {
        return twitterUrl;
    }
    
    public void setTwitterUrl(String twitterUrl) {
        this.twitterUrl = twitterUrl;
    }
    
    public String getFacebookUrl() {
        return facebookUrl;
    }
    
    public void setFacebookUrl(String facebookUrl) {
        this.facebookUrl = facebookUrl;
    }
    
    public String getTwitchUrl() {
        return twitchUrl;
    }
    
    public void setTwitchUrl(String twitchUrl) {
        this.twitchUrl = twitchUrl;
    }
    
    public String getYoutubeUrl() {
        return youtubeUrl;
    }
    
    public void setYoutubeUrl(String youtubeUrl) {
        this.youtubeUrl = youtubeUrl;
    }
    
    public String getTiktokUrl() {
        return tiktokUrl;
    }
    
    public void setTiktokUrl(String tiktokUrl) {
        this.tiktokUrl = tiktokUrl;
    }
    
    public String getInstagramUrl() {
        return instagramUrl;
    }
    
    public void setInstagramUrl(String instagramUrl) {
        this.instagramUrl = instagramUrl;
    }
    
    public User getRequestedBy() {
        return requestedBy;
    }
    
    public void setRequestedBy(User requestedBy) {
        this.requestedBy = requestedBy;
    }
    
    public LocalDateTime getRejectedAt() {
        return rejectedAt;
    }
    
    public void setRejectedAt(LocalDateTime rejectedAt) {
        this.rejectedAt = rejectedAt;
    }
    
    public String getRejectionReason() {
        return rejectionReason;
    }
    
    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }
}
