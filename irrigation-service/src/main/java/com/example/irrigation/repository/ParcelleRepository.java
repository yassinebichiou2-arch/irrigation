package com.example.irrigation.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import com.example.irrigation.entity.Parcelle;

import jakarta.persistence.LockModeType;

public interface ParcelleRepository extends JpaRepository<Parcelle, Long> {

	List<Parcelle> findByCapteurId(Long capteurId);

	/** Verrouille la parcelle : deux decisions simultanees ne creent pas deux arrosages. */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select p from Parcelle p where p.id = :id")
	Optional<Parcelle> trouverAvecVerrou(Long id);

}
