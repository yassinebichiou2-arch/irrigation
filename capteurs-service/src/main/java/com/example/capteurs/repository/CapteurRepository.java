package com.example.capteurs.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.capteurs.entity.Capteur;

public interface CapteurRepository extends JpaRepository<Capteur, Long> {
}
