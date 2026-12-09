package com.thirion.chickencoop.service;

import com.thirion.chickencoop.dto.BreedPerformanceDTO;
import com.thirion.chickencoop.entity.Chicken;
import com.thirion.chickencoop.entity.EggRecord;
import com.thirion.chickencoop.repository.ChickenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ChickenService {

    @Autowired
    private ChickenRepository chickenRepository;

    public List<Chicken> getAllAliveChickens(Long coopId) {
        if (coopId == null) return chickenRepository.findAllAlive();
        return chickenRepository.findAllAliveByCoopId(coopId);
    }

    public Optional<Chicken> getChickenById(@NonNull Long id, Long coopId) {
        Optional<Chicken> opt = chickenRepository.findById(id);
        if (coopId != null && opt.isPresent() && !coopId.equals(opt.get().getCoopId())) {
            return Optional.empty();
        }
        return opt;
    }

    public Chicken createChicken(@NonNull Chicken chicken, Long coopId) {
        chicken.setCoopId(coopId);
        normalizeOptionalFields(chicken);
        return chickenRepository.save(chicken);
    }

    public Optional<Chicken> updateChicken(@NonNull Long id, Chicken chickenDetails, Long coopId) {
        normalizeOptionalFields(chickenDetails);
        return chickenRepository.findById(id)
                .filter(c -> coopId == null || coopId.equals(c.getCoopId()))
                .map(chicken -> {
                    chicken.setName(chickenDetails.getName());
                    chicken.setBreed(chickenDetails.getBreed());
                    chicken.setBirthYear(chickenDetails.getBirthYear());
                    chicken.setLegBandNumber(chickenDetails.getLegBandNumber());
                    chicken.setBandColor(chickenDetails.getBandColor());
                    chicken.setBandLeg(chickenDetails.getBandLeg());
                    return chickenRepository.save(chicken);
                });
    }

    public boolean softDeleteChicken(@NonNull Long id, Long coopId) {
        return chickenRepository.findById(id)
                .filter(c -> coopId == null || coopId.equals(c.getCoopId()))
                .map(chicken -> {
                    chicken.markAsDead(LocalDate.now());
                    chickenRepository.save(chicken);
                    return true;
                })
                .orElse(false);
    }

    private void normalizeOptionalFields(Chicken chicken) {
        if (chicken.getBandColor() != null && chicken.getBandColor().isBlank()) {
            chicken.setBandColor(null);
        }
        if (chicken.getBandLeg() != null && chicken.getBandLeg().isBlank()) {
            chicken.setBandLeg(null);
        }
    }

    public List<BreedPerformanceDTO> getBreedPerformance() {
        List<Chicken> allChickens = chickenRepository.findAll();

        // Group chickens by breed
        Map<String, List<Chicken>> chickensByBreed = allChickens.stream()
                .collect(Collectors.groupingBy(Chicken::getBreed));

        List<BreedPerformanceDTO> performances = new ArrayList<>();

        for (Map.Entry<String, List<Chicken>> entry : chickensByBreed.entrySet()) {
            String breed = entry.getKey();
            List<Chicken> chickens = entry.getValue();

            long totalEggs = 0;
            long totalDaysLaying = 0;

            for (Chicken chicken : chickens) {
                List<EggRecord> eggRecords = chicken.getEggRecords();

                if (eggRecords.isEmpty()) {
                    continue; // Skip chickens with no egg records
                }

                // Find first egg date (when chicken started laying)
                LocalDate firstEggDate = eggRecords.stream()
                        .map(EggRecord::getDate)
                        .min(LocalDate::compareTo)
                        .orElse(null);

                if (firstEggDate == null) {
                    continue;
                }

                // Calculate end date (either death date or today)
                LocalDate endDate = chicken.getDeathDate() != null
                        ? chicken.getDeathDate()
                        : LocalDate.now();

                // Calculate days laying (from first egg to end date)
                long daysLaying = ChronoUnit.DAYS.between(firstEggDate, endDate) + 1;

                // Count total eggs for this chicken
                long chickenEggs = eggRecords.stream()
                        .mapToLong(EggRecord::getCount)
                        .sum();

                totalEggs += chickenEggs;
                totalDaysLaying += daysLaying;
            }

            if (totalDaysLaying > 0) {
                performances.add(new BreedPerformanceDTO(
                        breed,
                        totalEggs,
                        totalDaysLaying,
                        chickens.size()));
            }
        }

        // Sort by average eggs per day (descending) and assign ranks
        performances.sort((a, b) -> Double.compare(b.getAverageEggsPerDay(), a.getAverageEggsPerDay()));

        for (int i = 0; i < performances.size(); i++) {
            performances.get(i).setRank(i + 1);
        }

        return performances;
    }
}
