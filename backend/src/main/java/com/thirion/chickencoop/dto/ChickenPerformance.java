package com.thirion.chickencoop.dto;

import java.util.Map;

public class ChickenPerformance {
    private Long chickenId;
    private String chickenName;
    private int totalEggs;
    private double averageEggsPerDay;
    private int daysWithRecords;
    private Map<String, Integer> dailyEggCounts; // date -> egg count
    
    public ChickenPerformance() {}
    
    public ChickenPerformance(Long chickenId, String chickenName, int totalEggs, 
                             double averageEggsPerDay, int daysWithRecords,
                             Map<String, Integer> dailyEggCounts) {
        this.chickenId = chickenId;
        this.chickenName = chickenName;
        this.totalEggs = totalEggs;
        this.averageEggsPerDay = averageEggsPerDay;
        this.daysWithRecords = daysWithRecords;
        this.dailyEggCounts = dailyEggCounts;
    }
    
    public Long getChickenId() {
        return chickenId;
    }
    
    public void setChickenId(Long chickenId) {
        this.chickenId = chickenId;
    }
    
    public String getChickenName() {
        return chickenName;
    }
    
    public void setChickenName(String chickenName) {
        this.chickenName = chickenName;
    }
    
    public int getTotalEggs() {
        return totalEggs;
    }
    
    public void setTotalEggs(int totalEggs) {
        this.totalEggs = totalEggs;
    }
    
    public double getAverageEggsPerDay() {
        return averageEggsPerDay;
    }
    
    public void setAverageEggsPerDay(double averageEggsPerDay) {
        this.averageEggsPerDay = averageEggsPerDay;
    }
    
    public int getDaysWithRecords() {
        return daysWithRecords;
    }
    
    public void setDaysWithRecords(int daysWithRecords) {
        this.daysWithRecords = daysWithRecords;
    }
    
    public Map<String, Integer> getDailyEggCounts() {
        return dailyEggCounts;
    }
    
    public void setDailyEggCounts(Map<String, Integer> dailyEggCounts) {
        this.dailyEggCounts = dailyEggCounts;
    }
}
