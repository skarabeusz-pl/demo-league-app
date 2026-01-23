package com.skarabeusz.demo.model;

public enum MatchStatus {
    SCHEDULED,      // Match scheduled but not played
    IN_PROGRESS,    // Match currently being played
    COMPLETED,      // Match finished, score recorded
    POSTPONED,      // Match postponed to later date
    CANCELLED,      // Match cancelled
    WALKOVER        // One team didn't show up, automatic win
}
