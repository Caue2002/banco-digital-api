package com.caue.bancodigital.exception;

/**
 * Lançada quando uma regra de validação de negócio falha.
 * Mapeada para HTTP 400.
 */
public class ValidacaoException extends RuntimeException {

	public ValidacaoException(String mensagem) {
		super(mensagem);
	}

}
