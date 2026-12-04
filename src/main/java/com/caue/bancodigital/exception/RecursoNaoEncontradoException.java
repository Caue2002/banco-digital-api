package com.caue.bancodigital.exception;

/**
 * Lançada quando um recurso solicitado não é encontrado.
 * Mapeada para HTTP 404.
 */
public class RecursoNaoEncontradoException extends RuntimeException {

	public RecursoNaoEncontradoException(String mensagem) {
		super(mensagem);
	}

}
