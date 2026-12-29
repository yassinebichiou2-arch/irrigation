package com.example.irrigation.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.irrigation.entity.EvenementTraite;

public interface EvenementTraiteRepository extends JpaRepository<EvenementTraite, String> {
}
