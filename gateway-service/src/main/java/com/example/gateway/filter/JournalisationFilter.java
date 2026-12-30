package com.example.gateway.filter;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

/**
 * Filtre personnalise applique a toutes les routes :
 * - ajoute l'en-tete X-Correlation-Id, transmis au service et renvoye au client ;
 * - ecrit dans les logs la methode, le chemin, le statut et la duree.
 */
@Component
public class JournalisationFilter implements GlobalFilter, Ordered {

	public static final String EN_TETE = "X-Correlation-Id";

	private static final Logger log = LoggerFactory.getLogger(JournalisationFilter.class);

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
		String id = correlationId(exchange.getRequest().getHeaders().getFirst(EN_TETE));
		ServerWebExchange modifie = exchange.mutate().request(requete -> requete.header(EN_TETE, id)).build();
		modifie.getResponse().getHeaders().set(EN_TETE, id);

		long debut = System.nanoTime();
		return chain.filter(modifie).doFinally(signal -> log.info("[{}] {} {} -> {} ({} ms)", id,
				modifie.getRequest().getMethod(), modifie.getRequest().getURI().getPath(),
				modifie.getResponse().getStatusCode(), (System.nanoTime() - debut) / 1_000_000));
	}

	/** Garde l'identifiant du client s'il est correct, sinon en cree un. */
	private String correlationId(String recu) {
		return recu != null && recu.matches("[A-Za-z0-9-]{1,64}") ? recu : UUID.randomUUID().toString();
	}

	/** Premier filtre execute : la duree mesuree couvre tout le traitement. */
	@Override
	public int getOrder() {
		return Ordered.HIGHEST_PRECEDENCE;
	}

}
