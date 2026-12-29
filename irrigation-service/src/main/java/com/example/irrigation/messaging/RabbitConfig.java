package com.example.irrigation.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import tools.jackson.databind.json.JsonMapper;

/** Exchanges et queues, crees automatiquement dans RabbitMQ au demarrage. */
@Configuration
public class RabbitConfig {

	public static final String EXCHANGE = "irrigation.mesures.exchange";
	public static final String ROUTING_KEY = "mesure.enregistree.v1";
	public static final String QUEUE = "irrigation.mesures.queue";
	public static final String DLX = "irrigation.mesures.dlx";
	public static final String DLQ = "irrigation.mesures.dlq";

	@Bean
	TopicExchange mesuresExchange() {
		return new TopicExchange(EXCHANGE);
	}

	/** Un message rejete apres les retries part vers l'exchange DLX. */
	@Bean
	Queue mesuresQueue() {
		return QueueBuilder.durable(QUEUE).deadLetterExchange(DLX).deadLetterRoutingKey(DLQ).build();
	}

	@Bean
	Binding mesuresBinding(Queue mesuresQueue, TopicExchange mesuresExchange) {
		return BindingBuilder.bind(mesuresQueue).to(mesuresExchange).with(ROUTING_KEY);
	}

	@Bean
	DirectExchange mesuresDlx() {
		return new DirectExchange(DLX);
	}

	@Bean
	Queue mesuresDlq() {
		return QueueBuilder.durable(DLQ).build();
	}

	@Bean
	Binding mesuresDlqBinding(Queue mesuresDlq, DirectExchange mesuresDlx) {
		return BindingBuilder.bind(mesuresDlq).to(mesuresDlx).with(DLQ);
	}

	/** Lit les messages JSON. */
	@Bean
	MessageConverter jsonMessageConverter(JsonMapper jsonMapper) {
		return new JacksonJsonMessageConverter(jsonMapper);
	}

}
