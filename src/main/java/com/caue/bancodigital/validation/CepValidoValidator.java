package com.caue.bancodigital.validation;

import java.util.Optional;
import java.util.regex.Pattern;

import com.caue.bancodigital.model.Cliente;

/**
 * Verifica se o CEP possui o formato esperado (8 dígitos, com ou sem hífen).
 */
public class CepValidoValidator extends AbstractClienteValidator {

	private static final Pattern CEP_PATTERN = Pattern.compile("\\d{5}-?\\d{3}");

	@Override
	protected Optional<String> doValidate(Cliente cliente) {
		String cep = cliente.getEndereco().getCep().replaceAll("\\D", "");
		if (cep.length() != 8 || !CEP_PATTERN.matcher(cliente.getEndereco().getCep()).matches()) {
			return Optional.of("CEP inválido: informe 8 dígitos, com ou sem hífen");
		}
		return Optional.empty();
	}

}
