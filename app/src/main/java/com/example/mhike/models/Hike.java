package com.example.mhike.models;

public class Hike {
    public long id;
    public String name;
    public String location;
    public String dateIso;       // YYYY-MM-DD
    public String parking;       // "Yes" or "No"
    public double length;        // e.g., km
    public String difficulty;    // e.g., Easy/Moderate/Hard
    public String description;
    public String terrain;       // custom field 1
    public String estimatedTime; // custom field 2
    public String createdAtIso;

    public Hike() {}
}
