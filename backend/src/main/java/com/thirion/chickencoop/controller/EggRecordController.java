package com.thirion.chickencoop.controller;

import com.thirion.chickencoop.entity.EggRecord;
import com.thirion.chickencoop.dto.ChickenPerformance;
import com.thirion.chickencoop.service.EggRecordService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/egg-records")
@CrossOrigin(origins = {"http://localhost:5173", "${FRONTEND_URL:http://localhost:5173}"})
public class EggRecordController {
    
    @Autowired
    private EggRecordService eggRecordService;
    
    @GetMapping
    public List<EggRecord> getAllEggRecords(HttpServletRequest request) {
        Long coopId = (Long) request.getAttribute("coopId");
        return eggRecordService.getAllEggRecords(coopId);
    }
    
    @GetMapping("/date/{date}")
    public List<EggRecord> getEggRecordsByDate(@PathVariable String date, HttpServletRequest request) {
        Long coopId = (Long) request.getAttribute("coopId");
        return eggRecordService.getEggRecordsByDate(LocalDate.parse(date), coopId);
    }
    
    @GetMapping("/chicken/{chickenId}")
    public ResponseEntity<?> getEggRecordsByChicken(@PathVariable Long chickenId, HttpServletRequest request) {
        Long coopId = (Long) request.getAttribute("coopId");
        try {
            return ResponseEntity.ok(eggRecordService.getEggRecordsByChicken(chickenId, coopId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }
    
    @PostMapping
    public ResponseEntity<?> createEggRecord(@RequestBody EggRecord eggRecord, HttpServletRequest request) {
        Long coopId = (Long) request.getAttribute("coopId");
        try {
            EggRecord savedRecord = eggRecordService.createEggRecord(eggRecord, coopId);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedRecord);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEggRecord(@PathVariable Long id, HttpServletRequest request) {
        Long coopId = (Long) request.getAttribute("coopId");
        if (eggRecordService.deleteEggRecord(id, coopId)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/performance")
    public List<ChickenPerformance> getPerformanceStatistics(
            @RequestParam(required = false) String yearMonth) {
        YearMonth period = (yearMonth != null && !yearMonth.isEmpty())
                ? YearMonth.parse(yearMonth) : YearMonth.now();
        return eggRecordService.getPerformanceStatistics(period);
    }
}
