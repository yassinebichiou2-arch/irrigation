package com.example.irrigation.exception;

import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import feign.FeignException;

/** Transforme les exceptions en reponses HTTP claires. */
@RestControllerAdvice
public class GestionErreurs {

	@ExceptionHandler(RessourceIntrouvableException.class)
	ProblemDetail introuvable(RessourceIntrouvableException e) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
	}

	@ExceptionHandler(RegleMetierException.class)
	ProblemDetail regleMetier(RegleMetierException e) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	ProblemDetail validation(MethodArgumentNotValidException e) {
		String detail = e.getBindingResult().getFieldErrors().stream()
				.map(erreur -> erreur.getField() + " : " + erreur.getDefaultMessage())
				.collect(Collectors.joining(", "));
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
	}

	/** Le service Capteurs a repondu 404 : capteur inconnu ou sans mesure. */
	@ExceptionHandler(FeignException.NotFound.class)
	ProblemDetail mesureIntrouvable(FeignException.NotFound e) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Aucune mesure disponible pour ce capteur");
	}

	/** Capteurs en panne et pas de mesure connue assez recente. */
	@ExceptionHandler(MesureIndisponibleException.class)
	ProblemDetail mesureIndisponible(MesureIndisponibleException e) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
	}

}
