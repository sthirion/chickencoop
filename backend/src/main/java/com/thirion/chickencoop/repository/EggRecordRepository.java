package com.thirion.chickencoop.repository;

import com.thirion.chickencoop.entity.EggRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface EggRecordRepository extends JpaRepository<EggRecord, Long> {
    List<EggRecord> findByDate(LocalDate date);
    List<EggRecord> findByChickenId(Long chickenId);

    @Query("SELECT e FROM EggRecord e WHERE e.chicken.coopId = :coopId")
    List<EggRecord> findAllByCoopId(@Param("coopId") Long coopId);

    @Query("SELECT e FROM EggRecord e WHERE e.date = :date AND e.chicken.coopId = :coopId")
    List<EggRecord> findByDateAndCoopId(@Param("date") LocalDate date, @Param("coopId") Long coopId);
}
