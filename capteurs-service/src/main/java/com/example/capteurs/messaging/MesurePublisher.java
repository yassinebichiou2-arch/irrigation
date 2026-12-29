package com.example.capteurs.messaging;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import com.example.capteurs.entity.Mesure;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class MesurePublisher {

	private static final Logger log = LoggerFactory.getLogger(MesurePublisher.class);
	private static final int VERSION = 1;

	private final RabbitTemplate rabbitTemplate;

	/** Si RabbitMQ est arrete, la mesure reste enregistree : on signale seulement l'echec. */
	public void publier(Mesure mesure) {
		MesureEnregistreeEvent event = new MesureEnregistreeEvent(UUID.randomUUID().toString(), VERSION,
				mesure.getId(), mesure.getCapteurId(), mesure.getValeur(), mesure.getUnite(), mesure.getDateMesure());
		try {
			rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY, event);
			log.info("Mesure {} publiee : {} {}", mesure.getId(), mesure.getValeur(), mesure.getUnite());
		} catch (AmqpException e) {
			log.error("Mesure {} non publiee, RabbitMQ indisponible : {}", mesure.getId(), e.getMessage());
		}
	}

}
