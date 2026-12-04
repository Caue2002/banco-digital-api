package com.caue.bancodigital.exception;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Centraliza o tratamento de exceções da API, padronizando o corpo das
 * respostas de erro.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(RecursoNaoEncontradoException.class)
	public ResponseEntity<Map<String, Object>> handleNaoEncontrado(RecursoNaoEncontradoException ex) {
		return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage());
	}

	@ExceptionHandler(SaldoInsuficienteException.class)
	public ResponseEntity<Map<String, Object>> handleSaldoInsuficiente(SaldoInsuficienteException ex) {
		return buildResponse(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
	}

	@ExceptionHandler(ValidacaoException.class)
	public ResponseEntity<Map<String, Object>> handleValidacao(ValidacaoException ex) {
		return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, Object>> handleBeanValidation(MethodArgumentNotValidException ex) {
		String mensagem = ex.getBindingResult().getFieldErrors().stream()
				.map(erro -> erro.getField() + ": " + erro.getDefaultMessage())
				.reduce((a, b) -> a + "; " + b)
				.orElse("Dados inválidos");
		return buildResponse(HttpStatus.BAD_REQUEST, mensagem);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<Map<String, Object>> handleGenerico(Exception ex) {
		return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno do servidor");
	}

	private ResponseEntity<Map<String, Object>> buildResponse(HttpStatus status, String mensagem) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("timestamp", Instant.now().toString());
		body.put("status", status.value());
		body.put("erro", status.getReasonPhrase());
		body.put("mensagem", mensagem);
		return ResponseEntity.status(status).body(body);
	}

}
