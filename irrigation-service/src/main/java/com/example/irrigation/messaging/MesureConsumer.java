package com.example.irrigation.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.example.irrigation.service.EvenementService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class MesureConsumer {

	private static final Logger log = LoggerFactory.getLogger(MesureConsumer.class);
	private static final int VERSION = 1;

	private final EvenementService evenementService;

	/** Une exception ici declenche les retries, puis l'envoi dans la DLQ. */
	@RabbitListener(queues = RabbitConfig.QUEUE)
	public void recevoir(MesureEnregistreeEvent event) {
		log.info("Message recu : {}", event);
		if (event.version() != VERSION) {
			throw new IllegalArgumentException("Version de message non geree : " + event.version());
		}
		if (event.eventId() == null || event.capteurId() == null || event.valeur() == null
				|| event.unite() == null || event.dateMesure() == null) {
			throw new IllegalArgumentException("Message incomplet : " + event);
		}
		evenementService.traiter(event);
	}

}
