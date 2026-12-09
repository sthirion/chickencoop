package com.thirion.chickencoop.dto;

public class BreedPerformanceDTO {
    private String breed;
    private Long totalEggs;
    private Long totalDaysLaying;
    private Double averageEggsPerDay;
    private Integer chickenCount;
    private Integer rank;

    public BreedPerformanceDTO() {
    }

    public BreedPerformanceDTO(String breed, Long totalEggs, Long totalDaysLaying, Integer chickenCount) {
        this.breed = breed;
        this.totalEggs = totalEggs;
        this.totalDaysLaying = totalDaysLaying;
        this.chickenCount = chickenCount;
        this.averageEggsPerDay = totalDaysLaying > 0 ? (double) totalEggs / totalDaysLaying : 0.0;
    }

    public String getBreed() {
        return breed;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }

    public Long getTotalEggs() {
        return totalEggs;
    }

    public void setTotalEggs(Long totalEggs) {
        this.totalEggs = totalEggs;
    }

    public Long getTotalDaysLaying() {
        return totalDaysLaying;
    }

    public void setTotalDaysLaying(Long totalDaysLaying) {
        this.totalDaysLaying = totalDaysLaying;
    }

    public Double getAverageEggsPerDay() {
        return averageEggsPerDay;
    }

    public void setAverageEggsPerDay(Double averageEggsPerDay) {
        this.averageEggsPerDay = averageEggsPerDay;
    }

    public Integer getChickenCount() {
        return chickenCount;
    }

    public void setChickenCount(Integer chickenCount) {
        this.chickenCount = chickenCount;
    }

    public Integer getRank() {
        return rank;
    }

    public void setRank(Integer rank) {
        this.rank = rank;
    }
}
