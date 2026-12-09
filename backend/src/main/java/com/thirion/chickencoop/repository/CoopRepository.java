package com.thirion.chickencoop.repository;

import com.thirion.chickencoop.entity.Coop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CoopRepository extends JpaRepository<Coop, Long> {}
