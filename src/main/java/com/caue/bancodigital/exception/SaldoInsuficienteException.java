package com.caue.bancodigital.exception;

/**
 * Lançada quando uma operação exigiria saldo maior que o disponível.
 * Mapeada para HTTP 422.
 */
public class SaldoInsuficienteException extends RuntimeException {

	public SaldoInsuficienteException(String mensagem) {
		super(mensagem);
	}

}
