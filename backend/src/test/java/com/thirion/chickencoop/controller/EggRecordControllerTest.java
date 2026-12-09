package com.thirion.chickencoop.controller;

import com.thirion.chickencoop.entity.Chicken;
import com.thirion.chickencoop.entity.EggRecord;
import com.thirion.chickencoop.service.EggRecordService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EggRecordControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EggRecordService eggRecordService;

    @Test
    @WithMockUser
    void testGetAllEggRecords() throws Exception {
        Chicken chicken = new Chicken("Clucky", "Rhode Island Red", 2020);
        chicken.setId(1L);

        EggRecord record1 = new EggRecord();
        record1.setId(1L);
        record1.setChicken(chicken);
        record1.setDate(LocalDate.now());
        record1.setCount(1);

        EggRecord record2 = new EggRecord();
        record2.setId(2L);
        record2.setChicken(chicken);
        record2.setDate(LocalDate.now());
        record2.setCount(2);

        when(eggRecordService.getAllEggRecords(nullable(Long.class))).thenReturn(Arrays.asList(record1, record2));

        mockMvc.perform(get("/api/egg-records"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].count").value(1))
                .andExpect(jsonPath("$[1].count").value(2));
    }

    @Test
    @WithMockUser
    void testGetEggRecordsByChicken() throws Exception {
        Chicken chicken = new Chicken("Clucky", "Rhode Island Red", 2020);
        chicken.setId(1L);

        EggRecord record = new EggRecord();
        record.setId(1L);
        record.setChicken(chicken);
        record.setDate(LocalDate.now());
        record.setCount(1);

        when(eggRecordService.getEggRecordsByChicken(anyLong(), nullable(Long.class))).thenReturn(Arrays.asList(record));

        mockMvc.perform(get("/api/egg-records/chicken/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].count").value(1));
    }

    @Test
    @WithMockUser
    void testCreateEggRecord() throws Exception {
        Chicken chicken = new Chicken("Clucky", "Rhode Island Red", 2020);
        chicken.setId(1L);

        EggRecord record = new EggRecord();
        record.setId(1L);
        record.setChicken(chicken);
        record.setDate(LocalDate.now());
        record.setCount(1);

        when(eggRecordService.createEggRecord(any(EggRecord.class), nullable(Long.class))).thenReturn(record);

        mockMvc.perform(post("/api/egg-records")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"chickenId\":1,\"date\":\"2024-01-01\",\"count\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.count").value(1));
    }

    @Test
    @WithMockUser
    void testDeleteEggRecord() throws Exception {
        when(eggRecordService.deleteEggRecord(anyLong(), nullable(Long.class))).thenReturn(true);

        mockMvc.perform(delete("/api/egg-records/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser
    void testDeleteEggRecordNotFound() throws Exception {
        when(eggRecordService.deleteEggRecord(anyLong(), nullable(Long.class))).thenReturn(false);

        mockMvc.perform(delete("/api/egg-records/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void testCreateEggRecordWithNegativeCount() throws Exception {
        when(eggRecordService.createEggRecord(any(EggRecord.class), nullable(Long.class)))
                .thenThrow(new IllegalArgumentException("Egg count cannot be negative"));

        mockMvc.perform(post("/api/egg-records")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"chickenId\":1,\"date\":\"2024-01-01\",\"count\":-1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void testCreateEggRecordWithExcessiveCount() throws Exception {
        when(eggRecordService.createEggRecord(any(EggRecord.class), nullable(Long.class)))
                .thenThrow(new IllegalArgumentException("A chicken can lay a maximum of 2 eggs per day"));

        mockMvc.perform(post("/api/egg-records")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"chickenId\":1,\"date\":\"2024-01-01\",\"count\":5}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void testCreateEggRecordWithInvalidChicken() throws Exception {
        when(eggRecordService.createEggRecord(any(EggRecord.class), nullable(Long.class)))
                .thenThrow(new IllegalArgumentException("Chicken not found"));

        mockMvc.perform(post("/api/egg-records")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"chickenId\":999,\"date\":\"2024-01-01\",\"count\":1}"))
                .andExpect(status().isBadRequest());
    }
}
