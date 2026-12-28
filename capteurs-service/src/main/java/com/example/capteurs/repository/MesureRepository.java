package com.example.capteurs.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.capteurs.entity.Mesure;

public interface MesureRepository extends JpaRepository<Mesure, Long> {

	List<Mesure> findTop50ByCapteurIdOrderByDateMesureDescIdDesc(Long capteurId);

	Optional<Mesure> findFirstByCapteurIdOrderByDateMesureDescIdDesc(Long capteurId);

	void deleteByCapteurId(Long capteurId);

}
