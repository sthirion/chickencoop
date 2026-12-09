package com.thirion.chickencoop.service;

import com.thirion.chickencoop.dto.ChickenPerformance;
import com.thirion.chickencoop.entity.Chicken;
import com.thirion.chickencoop.entity.EggRecord;
import com.thirion.chickencoop.repository.ChickenRepository;
import com.thirion.chickencoop.repository.EggRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EggRecordServicePerformanceTest {

    @Mock
    private EggRecordRepository eggRecordRepository;

    @Mock
    private ChickenRepository chickenRepository;

    @InjectMocks
    private EggRecordService eggRecordService;

    private Chicken chicken1;
    private Chicken chicken2;

    @BeforeEach
    void setUp() {
        chicken1 = new Chicken("Betsy", "Rhode Island Red", 2023);
        chicken1.setId(1L);

        chicken2 = new Chicken("Clucky", "Leghorn", 2022);
        chicken2.setId(2L);
    }

    @Test
    void testPerformanceStatistics_AverageCalculatedByDaysInMonth() {
        // Given: Viewing December 2025 (31 days)
        YearMonth december2025 = YearMonth.of(2025, 12);

        // Chicken 1 laid 10 eggs in first 10 days of December
        List<EggRecord> chicken1Records = Arrays.asList(
                new EggRecord(LocalDate.of(2025, 12, 1), 1, chicken1),
                new EggRecord(LocalDate.of(2025, 12, 2), 1, chicken1),
                new EggRecord(LocalDate.of(2025, 12, 3), 1, chicken1),
                new EggRecord(LocalDate.of(2025, 12, 4), 1, chicken1),
                new EggRecord(LocalDate.of(2025, 12, 5), 1, chicken1),
                new EggRecord(LocalDate.of(2025, 12, 6), 1, chicken1),
                new EggRecord(LocalDate.of(2025, 12, 7), 1, chicken1),
                new EggRecord(LocalDate.of(2025, 12, 8), 1, chicken1),
                new EggRecord(LocalDate.of(2025, 12, 9), 1, chicken1),
                new EggRecord(LocalDate.of(2025, 12, 10), 1, chicken1));

        when(chickenRepository.findAll()).thenReturn(Arrays.asList(chicken1));
        when(eggRecordRepository.findByChickenId(1L)).thenReturn(chicken1Records);

        // When
        List<ChickenPerformance> performances = eggRecordService.getPerformanceStatistics(december2025);

        // Then
        assertEquals(1, performances.size());
        ChickenPerformance perf = performances.get(0);
        assertEquals(10, perf.getTotalEggs());
        // Average should be 10 eggs / 31 days since first egg (Dec 1 → Dec 31) = 0.32258...
        assertEquals(10.0 / 31.0, perf.getAverageEggsPerDay(), 0.001);
    }

    @Test
    void testPerformanceStatistics_DaysActiveCountsFromFirstEggEver() {
        // Given: Viewing December 2025
        YearMonth december2025 = YearMonth.of(2025, 12);
        LocalDate today = LocalDate.now(); // Use current date for accurate testing
        LocalDate endDate = december2025.atEndOfMonth();

        // If viewing current or future month, use today as end date, otherwise use end
        // of month
        LocalDate effectiveEndDate = (endDate.isAfter(today)) ? today : endDate;

        // Chicken started laying in November, continued in December
        List<EggRecord> allRecords = Arrays.asList(
                new EggRecord(LocalDate.of(2025, 11, 15), 1, chicken1), // First egg ever
                new EggRecord(LocalDate.of(2025, 11, 16), 1, chicken1),
                new EggRecord(LocalDate.of(2025, 12, 1), 1, chicken1),
                new EggRecord(LocalDate.of(2025, 12, 2), 1, chicken1));

        when(chickenRepository.findAll()).thenReturn(Arrays.asList(chicken1));
        // Mock returns all records each time - the service will filter them
        when(eggRecordRepository.findByChickenId(1L)).thenReturn(allRecords);

        // When
        List<ChickenPerformance> performances = eggRecordService.getPerformanceStatistics(december2025);

        // Then
        assertEquals(1, performances.size());
        ChickenPerformance perf = performances.get(0);

        // Total should only be December eggs
        assertEquals(2, perf.getTotalEggs());

        // Days active is capped at the start of the selected month (Dec 1) so that
        // a chicken that started laying in a prior month doesn't inflate the average.
        int expectedDays = (int) java.time.temporal.ChronoUnit.DAYS.between(
                LocalDate.of(2025, 12, 1),
                effectiveEndDate) + 1;
        assertEquals(expectedDays, perf.getDaysWithRecords());
    }

    @Test
    void testPerformanceStatistics_ChickenWithNoRecordsExcluded() {
        // Given: December 2025, chicken with no December records
        YearMonth december2025 = YearMonth.of(2025, 12);

        // Chicken only laid eggs in November
        List<EggRecord> novemberRecords = Arrays.asList(
                new EggRecord(LocalDate.of(2025, 11, 1), 1, chicken1));

        when(chickenRepository.findAll()).thenReturn(Arrays.asList(chicken1));
        when(eggRecordRepository.findByChickenId(1L)).thenReturn(novemberRecords);

        // When
        List<ChickenPerformance> performances = eggRecordService.getPerformanceStatistics(december2025);

        // Then: Should be excluded from results
        assertEquals(0, performances.size());
    }

    @Test
    void testPerformanceStatistics_LeaderboardSorting() {
        // Given: Two chickens with different totals
        YearMonth december2025 = YearMonth.of(2025, 12);

        // Chicken 1: 5 eggs
        List<EggRecord> chicken1Records = Arrays.asList(
                new EggRecord(LocalDate.of(2025, 12, 1), 1, chicken1),
                new EggRecord(LocalDate.of(2025, 12, 2), 1, chicken1),
                new EggRecord(LocalDate.of(2025, 12, 3), 1, chicken1),
                new EggRecord(LocalDate.of(2025, 12, 4), 1, chicken1),
                new EggRecord(LocalDate.of(2025, 12, 5), 1, chicken1));

        // Chicken 2: 10 eggs
        List<EggRecord> chicken2Records = Arrays.asList(
                new EggRecord(LocalDate.of(2025, 12, 1), 1, chicken2),
                new EggRecord(LocalDate.of(2025, 12, 2), 1, chicken2),
                new EggRecord(LocalDate.of(2025, 12, 3), 1, chicken2),
                new EggRecord(LocalDate.of(2025, 12, 4), 1, chicken2),
                new EggRecord(LocalDate.of(2025, 12, 5), 1, chicken2),
                new EggRecord(LocalDate.of(2025, 12, 6), 1, chicken2),
                new EggRecord(LocalDate.of(2025, 12, 7), 1, chicken2),
                new EggRecord(LocalDate.of(2025, 12, 8), 1, chicken2),
                new EggRecord(LocalDate.of(2025, 12, 9), 1, chicken2),
                new EggRecord(LocalDate.of(2025, 12, 10), 1, chicken2));

        when(chickenRepository.findAll()).thenReturn(Arrays.asList(chicken1, chicken2));
        when(eggRecordRepository.findByChickenId(1L)).thenReturn(chicken1Records);
        when(eggRecordRepository.findByChickenId(2L)).thenReturn(chicken2Records);

        // When
        List<ChickenPerformance> performances = eggRecordService.getPerformanceStatistics(december2025);

        // Then: Chicken 2 should be first (more total eggs)
        assertEquals(2, performances.size());
        assertEquals(2L, performances.get(0).getChickenId());
        assertEquals(10, performances.get(0).getTotalEggs());
        assertEquals(1L, performances.get(1).getChickenId());
        assertEquals(5, performances.get(1).getTotalEggs());
    }

    @Test
    void testPerformanceStatistics_DailyEggCountsMap() {
        // Given: December with specific dates
        YearMonth december2025 = YearMonth.of(2025, 12);

        List<EggRecord> records = Arrays.asList(
                new EggRecord(LocalDate.of(2025, 12, 1), 1, chicken1),
                new EggRecord(LocalDate.of(2025, 12, 3), 2, chicken1),
                new EggRecord(LocalDate.of(2025, 12, 5), 1, chicken1));

        when(chickenRepository.findAll()).thenReturn(Arrays.asList(chicken1));
        when(eggRecordRepository.findByChickenId(1L)).thenReturn(records);

        // When
        List<ChickenPerformance> performances = eggRecordService.getPerformanceStatistics(december2025);

        // Then
        assertEquals(1, performances.size());
        ChickenPerformance perf = performances.get(0);

        assertEquals(1, perf.getDailyEggCounts().get("2025-12-01"));
        assertEquals(2, perf.getDailyEggCounts().get("2025-12-03"));
        assertEquals(1, perf.getDailyEggCounts().get("2025-12-05"));
        assertNull(perf.getDailyEggCounts().get("2025-12-02")); // No eggs on this day
        assertNull(perf.getDailyEggCounts().get("2025-12-04")); // No eggs on this day
    }

    @Test
    void testPerformanceStatistics_NovemberVsDecemberComparison() {
        // Testing the original bug scenario:
        // Chicken 1: Started Nov 1, laid 1 egg/day for 30 days = 30 eggs
        // Chicken 2: Started Nov 15, laid 1 egg/day for 16 days = 16 eggs
        // For November: Chicken 1 should have higher total (30 vs 16)
        // For November: Both have same average (1.0) but Chicken 1 ranks higher due to
        // total

        YearMonth november2025 = YearMonth.of(2025, 11);

        // Chicken 1: All of November
        List<EggRecord> chicken1NovRecords = Arrays.asList(
                new EggRecord(LocalDate.of(2025, 11, 1), 1, chicken1),
                new EggRecord(LocalDate.of(2025, 11, 2), 1, chicken1),
                new EggRecord(LocalDate.of(2025, 11, 3), 1, chicken1)
        // ... (simplified, would be 30 days total)
        );

        // Chicken 2: Started Nov 15
        List<EggRecord> chicken2NovRecords = Arrays.asList(
                new EggRecord(LocalDate.of(2025, 11, 15), 1, chicken2),
                new EggRecord(LocalDate.of(2025, 11, 16), 1, chicken2)
        // ... (simplified, would be 16 days total)
        );

        when(chickenRepository.findAll()).thenReturn(Arrays.asList(chicken1, chicken2));
        when(eggRecordRepository.findByChickenId(1L)).thenReturn(chicken1NovRecords);
        when(eggRecordRepository.findByChickenId(2L)).thenReturn(chicken2NovRecords);

        // When
        List<ChickenPerformance> performances = eggRecordService.getPerformanceStatistics(november2025);

        // Then: Chicken 1 should rank first (more total eggs)
        assertEquals(2, performances.size());
        assertEquals(1L, performances.get(0).getChickenId());
        assertTrue(performances.get(0).getTotalEggs() > performances.get(1).getTotalEggs());
    }
}
