package com.thirion.chickencoop.repository;

import com.thirion.chickencoop.entity.Chicken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChickenRepository extends JpaRepository<Chicken, Long> {
    @Query("SELECT c FROM Chicken c WHERE c.deathDate IS NULL")
    List<Chicken> findAllAlive();

    @Query("SELECT c FROM Chicken c WHERE c.deathDate IS NULL AND c.coopId = :coopId")
    List<Chicken> findAllAliveByCoopId(@Param("coopId") Long coopId);
}
