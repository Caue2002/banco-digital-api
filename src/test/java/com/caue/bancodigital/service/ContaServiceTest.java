package com.caue.bancodigital.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.caue.bancodigital.exception.SaldoInsuficienteException;
import com.caue.bancodigital.model.Cliente;
import com.caue.bancodigital.model.ClienteRepository;
import com.caue.bancodigital.model.Conta;
import com.caue.bancodigital.model.ContaCorrente;
import com.caue.bancodigital.model.ContaPoupanca;
import com.caue.bancodigital.model.TipoConta;

@SpringBootTest
@Transactional
class ContaServiceTest {

	@Autowired
	private ContaService contaService;

	@Autowired
	private ClienteRepository clienteRepository;

	private Cliente cliente;

	@BeforeEach
	void setUp() {
		cliente = new Cliente();
		cliente.setNome("Cliente Teste");
		cliente = clienteRepository.save(cliente);
	}

	@Test
	void deveCriarContaCorrentePelaFactory() {
		Conta conta = contaService.abrirConta(cliente.getId(), TipoConta.CORRENTE);

		assertThat(conta).isInstanceOf(ContaCorrente.class);
		assertThat(conta.getNumero()).startsWith("CC-");
		assertThat(conta.getSaldo()).isEqualByComparingTo(BigDecimal.ZERO);
	}

	@Test
	void deveCriarContaPoupancaPelaFactory() {
		Conta conta = contaService.abrirConta(cliente.getId(), TipoConta.POUPANCA);

		assertThat(conta).isInstanceOf(ContaPoupanca.class);
		assertThat(conta.getNumero()).startsWith("PP-");
	}

	@Test
	void deveDepositarESacar() {
		Conta conta = contaService.abrirConta(cliente.getId(), TipoConta.CORRENTE);

		contaService.depositar(conta.getNumero(), new BigDecimal("100.00"));
		Conta aposDeposito = contaService.buscarPorNumero(conta.getNumero());
		assertThat(aposDeposito.getSaldo()).isEqualByComparingTo("100.00");

		contaService.sacar(conta.getNumero(), new BigDecimal("40.00"));
		Conta aposSaque = contaService.buscarPorNumero(conta.getNumero());
		assertThat(aposSaque.getSaldo()).isEqualByComparingTo("60.00");
	}

	@Test
	void deveTransferirEntreContasERegistrarNotificacao() {
		Conta origem = contaService.abrirConta(cliente.getId(), TipoConta.CORRENTE);
		Conta destino = contaService.abrirConta(cliente.getId(), TipoConta.POUPANCA);
		contaService.depositar(origem.getNumero(), new BigDecimal("200.00"));

		contaService.transferir(origem.getNumero(), destino.getNumero(), new BigDecimal("75.50"));

		assertThat(contaService.buscarPorNumero(origem.getNumero()).getSaldo())
				.isEqualByComparingTo("124.50");
		assertThat(contaService.buscarPorNumero(destino.getNumero()).getSaldo())
				.isEqualByComparingTo("75.50");
		assertThat(contaService.extrato(origem.getNumero()))
				.anySatisfy(t -> assertThat(t.getDescricao()).contains("Transferência"));
		assertThat(contaService.listarNotificacoes())
				.anySatisfy(n -> assertThat(n.getMensagem()).contains("75.5"));
	}

	@Test
	void deveRejeitarSaqueSemSaldo() {
		Conta conta = contaService.abrirConta(cliente.getId(), TipoConta.CORRENTE);

		assertThatThrownBy(() -> contaService.sacar(conta.getNumero(), new BigDecimal("10.00")))
				.isInstanceOf(SaldoInsuficienteException.class);
	}

	@Test
	void deveRejeitarTransferenciaParaMesmaConta() {
		Conta conta = contaService.abrirConta(cliente.getId(), TipoConta.CORRENTE);
		contaService.depositar(conta.getNumero(), new BigDecimal("50.00"));

		assertThatThrownBy(() -> contaService.transferir(
				conta.getNumero(), conta.getNumero(), new BigDecimal("10.00")))
				.hasMessageContaining("diferentes");
	}

}
