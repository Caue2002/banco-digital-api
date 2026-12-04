package com.caue.bancodigital.validation;

import java.util.Optional;

import com.caue.bancodigital.model.Cliente;

/**
 * Interface que define um elo da cadeia de validação.
 * Cada implementação valida uma única regra e delega para o próximo elo
 * quando a regra é atendida.
 */
public interface ClienteValidator {

	/**
	 * Valida o cliente conforme a regra deste elo.
	 *
	 * @return mensagem de erro caso a validação falhe, ou vazio se o cliente
	 *         passar nesta regra
	 */
	Optional<String> validate(Cliente cliente);

	ClienteValidator getNext();

	void setNext(ClienteValidator next);

}
