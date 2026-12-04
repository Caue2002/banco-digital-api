package com.caue.bancodigital.validation;

import org.springframework.stereotype.Component;

import com.caue.bancodigital.model.Cliente;

/**
 * Monta e expõe a cadeia de validação de {@link Cliente}.
 * Novas regras podem ser adicionadas encadeando novos
 * {@link ClienteValidator} sem alterar o serviço que a consome.
 */
@Component
public class ClienteValidationChain {

	private final ClienteValidator first;

	public ClienteValidationChain() {
		EnderecoObrigatorioValidator endereco = new EnderecoObrigatorioValidator();
		NomeObrigatorioValidator nome = new NomeObrigatorioValidator();
		CepValidoValidator cep = new CepValidoValidator();

		endereco.setNext(nome);
		nome.setNext(cep);

		this.first = endereco;
	}

	public void validate(Cliente cliente) {
		first.validate(cliente).ifPresent(erro -> {
			throw new com.caue.bancodigital.exception.ValidacaoException(erro);
		});
	}

}
