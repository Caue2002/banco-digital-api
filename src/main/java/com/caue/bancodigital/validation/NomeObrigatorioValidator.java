package com.caue.bancodigital.validation;

import java.util.Optional;

import com.caue.bancodigital.model.Cliente;

/**
 * Verifica se o nome do cliente foi informado.
 */
public class NomeObrigatorioValidator extends AbstractClienteValidator {

	@Override
	protected Optional<String> doValidate(Cliente cliente) {
		if (cliente.getNome() == null || cliente.getNome().isBlank()) {
			return Optional.of("Nome do cliente é obrigatório");
		}
		return Optional.empty();
	}

}
