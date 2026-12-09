package com.thirion.chickencoop.service;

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
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EggRecordServiceTest {

    @Mock
    private EggRecordRepository eggRecordRepository;

    @Mock
    private ChickenRepository chickenRepository;

    @InjectMocks
    private EggRecordService eggRecordService;

    private EggRecord testEggRecord;
    private Chicken testChicken;

    @BeforeEach
    void setUp() {
        testChicken = new Chicken("Henrietta", "Rhode Island Red", 2022);
        testEggRecord = new EggRecord(LocalDate.now(), 1, testChicken);
        testEggRecord.setChickenId(1L);
    }

    @Test
    void testGetAllEggRecords() {
        List<EggRecord> records = Arrays.asList(testEggRecord);
        when(eggRecordRepository.findAll()).thenReturn(records);

        List<EggRecord> result = eggRecordService.getAllEggRecords(null);

        assertEquals(1, result.size());
        verify(eggRecordRepository, times(1)).findAll();
    }

    @Test
    void testCreateEggRecord() {
        when(chickenRepository.findById(1L)).thenReturn(Optional.of(testChicken));
        when(eggRecordRepository.save(any(EggRecord.class))).thenReturn(testEggRecord);

        EggRecord result = eggRecordService.createEggRecord(testEggRecord, null);

        assertNotNull(result);
        verify(chickenRepository, times(1)).findById(1L);
        verify(eggRecordRepository, times(1)).save(any(EggRecord.class));
    }

    @Test
    void testCreateEggRecordWithTooManyEggs() {
        testEggRecord.setCount(3);

        assertThrows(IllegalArgumentException.class, () -> {
            eggRecordService.createEggRecord(testEggRecord, null);
        });

        verify(eggRecordRepository, never()).save(any(EggRecord.class));
    }

    @Test
    void testCreateEggRecordWithMaxEggs() {
        testEggRecord.setCount(2);
        when(chickenRepository.findById(1L)).thenReturn(Optional.of(testChicken));
        when(eggRecordRepository.save(any(EggRecord.class))).thenReturn(testEggRecord);

        EggRecord result = eggRecordService.createEggRecord(testEggRecord, null);

        assertNotNull(result);
        assertEquals(2, result.getCount());
        verify(eggRecordRepository, times(1)).save(any(EggRecord.class));
    }

    @Test
    void testCreateEggRecordChickenNotFound() {
        when(chickenRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            eggRecordService.createEggRecord(testEggRecord, null);
        });

        verify(eggRecordRepository, never()).save(any(EggRecord.class));
    }

    @Test
    void testDeleteEggRecord() {
        when(eggRecordRepository.existsById(1L)).thenReturn(true);

        boolean result = eggRecordService.deleteEggRecord(1L, null);

        assertTrue(result);
        verify(eggRecordRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteEggRecordNotFound() {
        when(eggRecordRepository.existsById(1L)).thenReturn(false);

        boolean result = eggRecordService.deleteEggRecord(1L, null);

        assertFalse(result);
        verify(eggRecordRepository, never()).deleteById(1L);
    }

    @Test
    void testCreateEggRecordWithNegativeCount() {
        testEggRecord.setCount(-1);

        assertThrows(IllegalArgumentException.class, () -> {
            eggRecordService.createEggRecord(testEggRecord, null);
        });

        verify(eggRecordRepository, never()).save(any(EggRecord.class));
    }

    @Test
    void testCreateEggRecordWrongCoop() {
        testChicken.setCoopId(1L);
        when(chickenRepository.findById(1L)).thenReturn(Optional.of(testChicken));

        assertThrows(IllegalArgumentException.class, () -> {
            eggRecordService.createEggRecord(testEggRecord, 2L);
        });

        verify(eggRecordRepository, never()).save(any(EggRecord.class));
    }

    @Test
    void testDeleteEggRecordWrongCoop() {
        testChicken.setCoopId(1L);
        when(eggRecordRepository.existsById(1L)).thenReturn(true);
        when(eggRecordRepository.findById(1L)).thenReturn(Optional.of(testEggRecord));
        when(chickenRepository.findById(1L)).thenReturn(Optional.of(testChicken));

        boolean result = eggRecordService.deleteEggRecord(1L, 2L);

        assertFalse(result);
        verify(eggRecordRepository, never()).deleteById(anyLong());
    }
}
