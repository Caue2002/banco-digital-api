package com.caue.bancodigital.factory;

import org.springframework.stereotype.Component;

import com.caue.bancodigital.model.Cliente;
import com.caue.bancodigital.model.Conta;
import com.caue.bancodigital.model.ContaCorrente;
import com.caue.bancodigital.model.ContaPoupanca;
import com.caue.bancodigital.model.ContaRepository;
import com.caue.bancodigital.model.TipoConta;

/**
 * <b>Factory</b>: centraliza a criação de contas bancárias, decidindo a
 * subclasse concreta ({@link ContaCorrente} ou {@link ContaPoupanca}) a
 * partir do {@link TipoConta} e gerando agência/número conforme o tipo.
 * O cliente do factory não precisa conhecer as classes concretas.
 */
@Component
public class ContaFactory {

	private final ContaRepository contaRepository;

	public ContaFactory(ContaRepository contaRepository) {
		this.contaRepository = contaRepository;
	}

	public Conta criarConta(Cliente titular, TipoConta tipo) {
		Conta conta = switch (tipo) {
			case CORRENTE -> new ContaCorrente();
			case POUPANCA -> new ContaPoupanca();
		};
		conta.setTitular(titular);
		conta.setAgencia("0001");
		conta.setNumero(gerarNumero(tipo));
		return conta;
	}

	private String gerarNumero(TipoConta tipo) {
		String prefixo = tipo == TipoConta.CORRENTE ? "CC" : "PP";
		long sequencia = contaRepository.count() + 1;
		return String.format("%s-%04d", prefixo, sequencia);
	}

}
