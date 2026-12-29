package com.example.irrigation.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** "capteurs-service" est le nom enregistre dans Eureka : aucune adresse en dur. */
@FeignClient(name = "capteurs-service")
public interface CapteursClient {

	@GetMapping("/api/capteurs/{capteurId}/mesures/derniere")
	MesureDto derniereMesure(@PathVariable("capteurId") Long capteurId);

}
