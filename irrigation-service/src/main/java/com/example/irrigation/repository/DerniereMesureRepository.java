package com.example.irrigation.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.irrigation.entity.DerniereMesure;

public interface DerniereMesureRepository extends JpaRepository<DerniereMesure, Long> {
}
