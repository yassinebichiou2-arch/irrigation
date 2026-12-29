package com.example.capteurs.messaging;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import tools.jackson.databind.json.JsonMapper;

@Configuration
public class RabbitConfig {

	public static final String EXCHANGE = "irrigation.mesures.exchange";
	public static final String ROUTING_KEY = "mesure.enregistree.v1";

	@Bean
	TopicExchange mesuresExchange() {
		return new TopicExchange(EXCHANGE);
	}

	/** Envoie les messages en JSON. */
	@Bean
	MessageConverter jsonMessageConverter(JsonMapper jsonMapper) {
		return new JacksonJsonMessageConverter(jsonMapper);
	}

}
