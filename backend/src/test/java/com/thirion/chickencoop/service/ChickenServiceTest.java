package com.thirion.chickencoop.service;

import com.thirion.chickencoop.entity.Chicken;
import com.thirion.chickencoop.repository.ChickenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChickenServiceTest {

    @Mock
    private ChickenRepository chickenRepository;

    @InjectMocks
    private ChickenService chickenService;

    private Chicken testChicken;

    @BeforeEach
    void setUp() {
        testChicken = new Chicken("Henrietta", "Rhode Island Red", 2022);
    }

    @Test
    void testGetAllAliveChickens() {
        List<Chicken> chickens = Arrays.asList(testChicken);
        when(chickenRepository.findAllAlive()).thenReturn(chickens);

        List<Chicken> result = chickenService.getAllAliveChickens(null);

        assertEquals(1, result.size());
        assertEquals("Henrietta", result.get(0).getName());
        verify(chickenRepository, times(1)).findAllAlive();
    }

    @Test
    void testGetChickenById() {
        when(chickenRepository.findById(1L)).thenReturn(Optional.of(testChicken));

        Optional<Chicken> result = chickenService.getChickenById(1L, null);

        assertTrue(result.isPresent());
        assertEquals("Henrietta", result.get().getName());
        verify(chickenRepository, times(1)).findById(1L);
    }

    @Test
    void testCreateChicken() {
        when(chickenRepository.save(any(Chicken.class))).thenReturn(testChicken);

        Chicken result = chickenService.createChicken(testChicken, null);

        assertNotNull(result);
        assertEquals("Henrietta", result.getName());
        verify(chickenRepository, times(1)).save(testChicken);
    }

    @Test
    void testUpdateChicken() {
        Chicken updatedDetails = new Chicken("Henrietta Updated", "Leghorn", 2021);
        when(chickenRepository.findById(1L)).thenReturn(Optional.of(testChicken));
        when(chickenRepository.save(any(Chicken.class))).thenReturn(testChicken);

        Optional<Chicken> result = chickenService.updateChicken(1L, updatedDetails, null);

        assertTrue(result.isPresent());
        verify(chickenRepository, times(1)).findById(1L);
        verify(chickenRepository, times(1)).save(any(Chicken.class));
    }

    @Test
    void testSoftDeleteChicken() {
        when(chickenRepository.findById(1L)).thenReturn(Optional.of(testChicken));
        when(chickenRepository.save(any(Chicken.class))).thenReturn(testChicken);

        boolean result = chickenService.softDeleteChicken(1L, null);

        assertTrue(result);
        verify(chickenRepository, times(1)).findById(1L);
        verify(chickenRepository, times(1)).save(any(Chicken.class));
    }

    @Test
    void testSoftDeleteChickenNotFound() {
        when(chickenRepository.findById(1L)).thenReturn(Optional.empty());

        boolean result = chickenService.softDeleteChicken(1L, null);

        assertFalse(result);
        verify(chickenRepository, times(1)).findById(1L);
        verify(chickenRepository, never()).save(any(Chicken.class));
    }

    @Test
    void testGetAllAliveChickensForCoop() {
        testChicken.setCoopId(1L);
        when(chickenRepository.findAllAliveByCoopId(1L)).thenReturn(Arrays.asList(testChicken));

        List<Chicken> result = chickenService.getAllAliveChickens(1L);

        assertEquals(1, result.size());
        verify(chickenRepository).findAllAliveByCoopId(1L);
        verify(chickenRepository, never()).findAllAlive();
    }

    @Test
    void testGetChickenByIdWrongCoop() {
        testChicken.setCoopId(1L);
        when(chickenRepository.findById(1L)).thenReturn(Optional.of(testChicken));

        Optional<Chicken> result = chickenService.getChickenById(1L, 2L);

        assertFalse(result.isPresent());
    }

    @Test
    void testUpdateChickenWrongCoop() {
        testChicken.setCoopId(1L);
        when(chickenRepository.findById(1L)).thenReturn(Optional.of(testChicken));

        Optional<Chicken> result = chickenService.updateChicken(1L, new Chicken("X", "Y", 2020), 2L);

        assertFalse(result.isPresent());
        verify(chickenRepository, never()).save(any(Chicken.class));
    }

    @Test
    void testSoftDeleteChickenWrongCoop() {
        testChicken.setCoopId(1L);
        when(chickenRepository.findById(1L)).thenReturn(Optional.of(testChicken));

        boolean result = chickenService.softDeleteChicken(1L, 2L);

        assertFalse(result);
        verify(chickenRepository, never()).save(any(Chicken.class));
    }
}
