package com.example.mhike.models;

public class Observation {
    public long id;
    public long hikeId;
    public String observationText;
    public String observedAtIso; // ISO timestamp
    public String comments;

    public Observation() {}
}
