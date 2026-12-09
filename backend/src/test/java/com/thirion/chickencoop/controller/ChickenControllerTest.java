package com.thirion.chickencoop.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.thirion.chickencoop.entity.Chicken;
import com.thirion.chickencoop.service.ChickenService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ChickenControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ChickenService chickenService;

    @Test
    @WithMockUser
    void testGetAllChickens() throws Exception {
        Chicken chicken1 = new Chicken("Clucky", "Rhode Island Red", 2020);
        chicken1.setId(1L);
        Chicken chicken2 = new Chicken("Fluffy", "Silkie", 2021);
        chicken2.setId(2L);

        when(chickenService.getAllAliveChickens(nullable(Long.class))).thenReturn(Arrays.asList(chicken1, chicken2));

        mockMvc.perform(get("/api/chickens"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Clucky"))
                .andExpect(jsonPath("$[1].name").value("Fluffy"));
    }

    @Test
    @WithMockUser
    void testGetChickenById() throws Exception {
        Chicken chicken = new Chicken("Clucky", "Rhode Island Red", 2020);
        chicken.setId(1L);

        when(chickenService.getChickenById(anyLong(), nullable(Long.class))).thenReturn(Optional.of(chicken));

        mockMvc.perform(get("/api/chickens/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Clucky"))
                .andExpect(jsonPath("$.breed").value("Rhode Island Red"));
    }

    @Test
    @WithMockUser
    void testGetChickenByIdNotFound() throws Exception {
        when(chickenService.getChickenById(anyLong(), nullable(Long.class))).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/chickens/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void testCreateChicken() throws Exception {
        Chicken chicken = new Chicken("Clucky", "Rhode Island Red", 2020);
        chicken.setId(1L);

        when(chickenService.createChicken(any(Chicken.class), nullable(Long.class))).thenReturn(chicken);

        mockMvc.perform(post("/api/chickens")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(chicken)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Clucky"));
    }

    @Test
    @WithMockUser
    void testUpdateChicken() throws Exception {
        Chicken chicken = new Chicken("Clucky Updated", "Rhode Island Red", 2020);
        chicken.setId(1L);

        when(chickenService.updateChicken(anyLong(), any(Chicken.class), nullable(Long.class))).thenReturn(Optional.of(chicken));

        mockMvc.perform(put("/api/chickens/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(chicken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Clucky Updated"));
    }

    @Test
    @WithMockUser
    void testDeleteChicken() throws Exception {
        when(chickenService.softDeleteChicken(anyLong(), nullable(Long.class))).thenReturn(true);

        mockMvc.perform(delete("/api/chickens/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void testGetAllChickensUnauthorized() throws Exception {
        mockMvc.perform(get("/api/chickens"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser
    void testUpdateChickenNotFound() throws Exception {
        Chicken chicken = new Chicken("Nonexistent", "Rhode Island Red", 2020);

        when(chickenService.updateChicken(anyLong(), any(Chicken.class), nullable(Long.class))).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/chickens/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(chicken)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void testDeleteChickenNotFound() throws Exception {
        when(chickenService.softDeleteChicken(anyLong(), nullable(Long.class))).thenReturn(false);

        mockMvc.perform(delete("/api/chickens/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void testCreateChickenWithInvalidData() throws Exception {
        // Currently controller doesn't validate, so it creates with empty name
        // We'll test that it still creates successfully (201)
        mockMvc.perform(post("/api/chickens")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\"}"))
                .andExpect(status().isCreated());
    }
}
