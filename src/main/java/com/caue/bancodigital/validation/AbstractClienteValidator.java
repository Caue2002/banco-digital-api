package com.caue.bancodigital.validation;

import java.util.Optional;

import com.caue.bancodigital.model.Cliente;

/**
 * Elo base da cadeia: implementa o encadeamento delegando para o próximo
 * validador quando a regra local é atendida.
 */
public abstract class AbstractClienteValidator implements ClienteValidator {

	private ClienteValidator next;

	@Override
	public Optional<String> validate(Cliente cliente) {
		Optional<String> erro = doValidate(cliente);
		if (erro.isPresent() || getNext() == null) {
			return erro;
		}
		return getNext().validate(cliente);
	}

	protected abstract Optional<String> doValidate(Cliente cliente);

	@Override
	public ClienteValidator getNext() {
		return next;
	}

	@Override
	public void setNext(ClienteValidator next) {
		this.next = next;
	}

}
