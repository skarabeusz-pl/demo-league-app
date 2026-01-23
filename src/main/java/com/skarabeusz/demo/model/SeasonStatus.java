package com.skarabeusz.demo.model;

public enum SeasonStatus {
    DRAFT,              // Season created but not published
    REGISTRATION_OPEN,  // Teams can register
    REGISTRATION_CLOSED,// Registration period ended, teams being assigned
    IN_PROGRESS,        // Season is active, matches being played
    COMPLETED,          // Season finished
    ARCHIVED            // Old season archived
}
