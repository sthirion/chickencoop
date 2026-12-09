package com.thirion.chickencoop.service;

import com.thirion.chickencoop.entity.EggRecord;
import com.thirion.chickencoop.entity.Chicken;
import com.thirion.chickencoop.repository.EggRecordRepository;
import com.thirion.chickencoop.repository.ChickenRepository;
import com.thirion.chickencoop.dto.ChickenPerformance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class EggRecordService {
    
    private static final int MAX_EGGS_PER_DAY = 2;
    
    @Autowired
    private EggRecordRepository eggRecordRepository;
    
    @Autowired
    private ChickenRepository chickenRepository;
    
    public List<EggRecord> getAllEggRecords(Long coopId) {
        if (coopId == null) return eggRecordRepository.findAll();
        return eggRecordRepository.findAllByCoopId(coopId);
    }
    
    public List<EggRecord> getEggRecordsByDate(LocalDate date, Long coopId) {
        if (coopId == null) return eggRecordRepository.findByDate(date);
        return eggRecordRepository.findByDateAndCoopId(date, coopId);
    }
    
    public List<EggRecord> getEggRecordsByChicken(Long chickenId, Long coopId) {
        if (coopId != null) {
            Chicken chicken = chickenRepository.findById(chickenId)
                    .orElseThrow(() -> new IllegalArgumentException("Chicken not found"));
            if (!coopId.equals(chicken.getCoopId())) {
                throw new IllegalArgumentException("Chicken does not belong to your coop");
            }
        }
        return eggRecordRepository.findByChickenId(chickenId);
    }
    
    public EggRecord createEggRecord(EggRecord eggRecord, Long coopId) {
        if (eggRecord.getCount() < 0) {
            throw new IllegalArgumentException("Egg count cannot be negative");
        }
        
        if (eggRecord.getCount() > MAX_EGGS_PER_DAY) {
            throw new IllegalArgumentException("A chicken can lay a maximum of " + MAX_EGGS_PER_DAY + " eggs per day");
        }
        
        if (eggRecord.getChickenId() != null) {
            Chicken chicken = chickenRepository.findById(eggRecord.getChickenId())
                    .orElseThrow(() -> new IllegalArgumentException("Chicken not found"));
            if (coopId != null && !coopId.equals(chicken.getCoopId())) {
                throw new IllegalArgumentException("Chicken does not belong to your coop");
            }
            eggRecord.setChicken(chicken);
        }
        
        return eggRecordRepository.save(eggRecord);
    }
    
    public boolean deleteEggRecord(Long id, Long coopId) {
        if (!eggRecordRepository.existsById(id)) return false;
        if (coopId != null) {
            EggRecord record = eggRecordRepository.findById(id).orElse(null);
            if (record == null) return false;
            Chicken chicken = chickenRepository.findById(record.getChickenId()).orElse(null);
            if (chicken == null || !coopId.equals(chicken.getCoopId())) return false;
        }
        eggRecordRepository.deleteById(id);
        return true;
    }
    
    public List<ChickenPerformance> getPerformanceStatistics(YearMonth yearMonth) {
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();
        LocalDate today = LocalDate.now();
        
        // If viewing current or future month, use today as end date
        LocalDate effectiveEndDate = (endDate.isAfter(today)) ? today : endDate;
        
        List<Chicken> allChickens = chickenRepository.findAll();
        List<ChickenPerformance> performanceList = new ArrayList<>();
        
        for (Chicken chicken : allChickens) {
            List<EggRecord> records = eggRecordRepository.findByChickenId(chicken.getId())
                    .stream()
                    .filter(record -> !record.getDate().isBefore(startDate) && !record.getDate().isAfter(endDate))
                    .collect(Collectors.toList());
            
            if (records.isEmpty()) {
                continue; // Skip chickens with no records in this period
            }
            
            int totalEggs = records.stream()
                    .mapToInt(EggRecord::getCount)
                    .sum();
            
            // Create a map of daily egg counts
            Map<String, Integer> dailyEggCounts = records.stream()
                    .collect(Collectors.toMap(
                            record -> record.getDate().toString(),
                            EggRecord::getCount,
                            Integer::sum // In case there are duplicate dates (shouldn't happen, but for safety)
                    ));
            
            // Find the VERY FIRST date this chicken ever laid eggs (across all time)
            List<EggRecord> allRecords = eggRecordRepository.findByChickenId(chicken.getId());
            LocalDate firstEggDateEver = allRecords.stream()
                    .map(EggRecord::getDate)
                    .min(LocalDate::compareTo)
                    .orElse(startDate);
            
            // Calculate days active within the selected month (capped at month start so a
            // chicken that began laying in a prior month doesn't inflate the denominator)
            LocalDate activeFrom = firstEggDateEver.isBefore(startDate) ? startDate : firstEggDateEver;
            int daysSinceFirstEgg = (int) java.time.temporal.ChronoUnit.DAYS.between(activeFrom, effectiveEndDate) + 1;
            
            double averageEggsPerDay = daysSinceFirstEgg > 0 ? (double) totalEggs / daysSinceFirstEgg : 0.0;
            
            ChickenPerformance performance = new ChickenPerformance(
                    chicken.getId(),
                    chicken.getName(),
                    totalEggs,
                    averageEggsPerDay,
                    daysSinceFirstEgg,
                    dailyEggCounts
            );
            
            performanceList.add(performance);
        }
        
        // Sort by total eggs (descending), then by average (descending)
        performanceList.sort((a, b) -> {
            int totalCompare = Integer.compare(b.getTotalEggs(), a.getTotalEggs());
            if (totalCompare != 0) {
                return totalCompare;
            }
            return Double.compare(b.getAverageEggsPerDay(), a.getAverageEggsPerDay());
        });
        
        return performanceList;
    }
}
