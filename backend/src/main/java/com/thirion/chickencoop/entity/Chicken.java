package com.thirion.chickencoop.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "chickens")
public class Chicken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String breed;

    @Column(nullable = false)
    private Integer birthYear;

    @Column(name = "death_date")
    private LocalDate deathDate;

    @Column(name = "leg_band_number", unique = true)
    private Integer legBandNumber;

    @Column(name = "band_color")
    private String bandColor;

    @Column(name = "band_leg")
    private String bandLeg;

    @Column(name = "coop_id")
    private Long coopId;

    @OneToMany(mappedBy = "chicken", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EggRecord> eggRecords = new ArrayList<>();

    public Chicken() {
    }

    public Chicken(String name, String breed, Integer birthYear) {
        this.name = name;
        this.breed = breed;
        this.birthYear = birthYear;
    }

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

    public String getBreed() {
        return breed;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }

    public Integer getBirthYear() {
        return birthYear;
    }

    public void setBirthYear(Integer birthYear) {
        this.birthYear = birthYear;
    }

    public List<EggRecord> getEggRecords() {
        return eggRecords;
    }

    public void setEggRecords(List<EggRecord> eggRecords) {
        this.eggRecords = eggRecords;
    }

    public LocalDate getDeathDate() {
        return deathDate;
    }

    public void setDeathDate(LocalDate deathDate) {
        this.deathDate = deathDate;
    }

    public boolean isAlive() {
        return deathDate == null;
    }

    public void markAsDead(LocalDate date) {
        this.deathDate = date;
    }

    public Integer getLegBandNumber() {
        return legBandNumber;
    }

    public void setLegBandNumber(Integer legBandNumber) {
        this.legBandNumber = legBandNumber;
    }

    public String getBandColor() {
        return bandColor;
    }

    public void setBandColor(String bandColor) {
        this.bandColor = bandColor;
    }

    public String getBandLeg() {
        return bandLeg;
    }

    public void setBandLeg(String bandLeg) {
        this.bandLeg = bandLeg;
    }

    public Long getCoopId() {
        return coopId;
    }

    public void setCoopId(Long coopId) {
        this.coopId = coopId;
    }
}
