package com.thirion.chickencoop.controller;

import com.thirion.chickencoop.dto.BreedPerformanceDTO;
import com.thirion.chickencoop.entity.Chicken;
import com.thirion.chickencoop.service.ChickenService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chickens")
@CrossOrigin(origins = { "http://localhost:5173", "${FRONTEND_URL:http://localhost:5173}" })
public class ChickenController {

    @Autowired
    private ChickenService chickenService;

    @GetMapping
    public List<Chicken> getAllChickens(HttpServletRequest request) {
        Long coopId = (Long) request.getAttribute("coopId");
        return chickenService.getAllAliveChickens(coopId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Chicken> getChickenById(@PathVariable Long id, HttpServletRequest request) {
        Long coopId = (Long) request.getAttribute("coopId");
        return chickenService.getChickenById(id, coopId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Chicken> createChicken(@RequestBody Chicken chicken, HttpServletRequest request) {
        Long coopId = (Long) request.getAttribute("coopId");
        Chicken savedChicken = chickenService.createChicken(chicken, coopId);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedChicken);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Chicken> updateChicken(@PathVariable Long id, @RequestBody Chicken chickenDetails,
            HttpServletRequest request) {
        Long coopId = (Long) request.getAttribute("coopId");
        return chickenService.updateChicken(id, chickenDetails, coopId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteChicken(@PathVariable Long id, HttpServletRequest request) {
        Long coopId = (Long) request.getAttribute("coopId");
        if (chickenService.softDeleteChicken(id, coopId)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/breed-performance")
    public ResponseEntity<List<BreedPerformanceDTO>> getBreedPerformance() {
        List<BreedPerformanceDTO> performance = chickenService.getBreedPerformance();
        return ResponseEntity.ok(performance);
    }
}
