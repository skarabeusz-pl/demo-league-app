package com.skarabeusz.demo.model;

public enum RegistrationStatus {
    PENDING,        // Team applied, waiting for admin review
    APPROVED,       // Admin approved, team accepted
    REJECTED,       // Admin rejected the application
    WITHDRAWN,      // Team withdrew their application
    ASSIGNED        // Team has been assigned to a division
}
