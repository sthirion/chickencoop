package com.thirion.chickencoop.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "egg_records")
public class EggRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private LocalDate date;
    
    @Column(nullable = false)
    private Integer count;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chicken_id")
    @JsonIgnore
    private Chicken chicken;
    
    @Column(name = "chicken_id", insertable = false, updatable = false)
    private Long chickenId;
    
    public EggRecord() {}
    
    public EggRecord(LocalDate date, Integer count, Chicken chicken) {
        this.date = date;
        this.count = count;
        this.chicken = chicken;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public LocalDate getDate() {
        return date;
    }
    
    public void setDate(LocalDate date) {
        this.date = date;
    }
    
    public Integer getCount() {
        return count;
    }
    
    public void setCount(Integer count) {
        this.count = count;
    }
    
    public Chicken getChicken() {
        return chicken;
    }
    
    public void setChicken(Chicken chicken) {
        this.chicken = chicken;
    }
    
    public Long getChickenId() {
        return chickenId;
    }
    
    public void setChickenId(Long chickenId) {
        this.chickenId = chickenId;
    }
}
