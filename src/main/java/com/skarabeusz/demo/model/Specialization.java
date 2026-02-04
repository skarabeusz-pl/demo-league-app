package com.skarabeusz.demo.model;

@SuppressWarnings("java:S1220") // False positive: file is in named package
public enum Specialization {
    NONE,
    // Striker specializations
    THE_GOALSCORER,
    THE_FALSE_9,
    THE_ALLROUNDER,
    // Midfielder specializations
    THE_DEFENDER,
    THE_PLAYMAKER,
    BOX_TO_BOX,
    THE_STRIKER,
    THE_WINGER,
    // Defender specializations (shares THE_PLAYMAKER, THE_WINGER)
    THE_WALL,
    THE_VERSATILE,
    // Goalkeeper specializations (shares THE_WALL)
    THE_SWEEPER,
    THE_ARTIST;
    
    public String getDisplayName() {
        return switch (this) {
            case NONE -> "None";
            case THE_GOALSCORER -> "The Goalscorer";
            case THE_FALSE_9 -> "The False 9";
            case THE_ALLROUNDER -> "The Allrounder";
            case THE_DEFENDER -> "The Defender";
            case THE_PLAYMAKER -> "The Playmaker";
            case BOX_TO_BOX -> "Box-to-Box";
            case THE_STRIKER -> "The Striker";
            case THE_WINGER -> "The Winger";
            case THE_WALL -> "The Wall";
            case THE_VERSATILE -> "The Versatile";
            case THE_SWEEPER -> "The Sweeper";
            case THE_ARTIST -> "The Artist";
        };
    }
}
