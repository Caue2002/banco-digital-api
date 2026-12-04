package com.caue.bancodigital.validation;

import java.util.Optional;

import com.caue.bancodigital.model.Cliente;

/**
 * Verifica se o cliente possui um endereço associado.
 */
public class EnderecoObrigatorioValidator extends AbstractClienteValidator {

	@Override
	protected Optional<String> doValidate(Cliente cliente) {
		if (cliente.getEndereco() == null || cliente.getEndereco().getCep() == null
				|| cliente.getEndereco().getCep().isBlank()) {
			return Optional.of("Endereço com CEP é obrigatório");
		}
		return Optional.empty();
	}

}
