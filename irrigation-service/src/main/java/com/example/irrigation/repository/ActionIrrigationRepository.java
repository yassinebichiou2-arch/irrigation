package com.example.irrigation.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.irrigation.entity.ActionIrrigation;
import com.example.irrigation.entity.StatutAction;

public interface ActionIrrigationRepository extends JpaRepository<ActionIrrigation, Long> {

	Optional<ActionIrrigation> findFirstByParcelleIdAndStatut(Long parcelleId, StatutAction statut);

	List<ActionIrrigation> findByParcelleIdOrderByDateDebutDescIdDesc(Long parcelleId);

	void deleteByParcelleId(Long parcelleId);

}
