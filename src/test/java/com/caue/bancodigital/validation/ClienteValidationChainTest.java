package com.caue.bancodigital.validation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.caue.bancodigital.exception.ValidacaoException;
import com.caue.bancodigital.model.Cliente;
import com.caue.bancodigital.model.Endereco;

class ClienteValidationChainTest {

	private final ClienteValidationChain chain = new ClienteValidationChain();

	private Cliente clienteValido() {
		Cliente cliente = new Cliente();
		cliente.setNome("Maria Silva");
		Endereco endereco = new Endereco();
		endereco.setCep("01310-100");
		cliente.setEndereco(endereco);
		return cliente;
	}

	@Test
	void deveAceitarClienteValido() {
		chain.validate(clienteValido());
	}

	@Test
	void deveRejeitarClienteSemEndereco() {
		Cliente cliente = clienteValido();
		cliente.setEndereco(null);

		assertThatThrownBy(() -> chain.validate(cliente))
				.isInstanceOf(ValidacaoException.class)
				.hasMessageContaining("Endereço");
	}

	@Test
	void deveRejeitarClienteSemNome() {
		Cliente cliente = clienteValido();
		cliente.setNome("  ");

		assertThatThrownBy(() -> chain.validate(cliente))
				.isInstanceOf(ValidacaoException.class)
				.hasMessageContaining("Nome");
	}

	@Test
	void deveRejeitarCepInvalido() {
		Cliente cliente = clienteValido();
		cliente.getEndereco().setCep("123");

		assertThatThrownBy(() -> chain.validate(cliente))
				.isInstanceOf(ValidacaoException.class)
				.hasMessageContaining("CEP");
	}

	@Test
	void deveAceitarCepSemHifen() {
		Cliente cliente = clienteValido();
		cliente.getEndereco().setCep("01310100");

		chain.validate(cliente);
		assertThat(cliente.getEndereco().getCep()).isEqualTo("01310100");
	}

}
