package com.caue.bancodigital.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.StreamSupport;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.caue.bancodigital.event.TransferenciaRealizadaEvent;
import com.caue.bancodigital.exception.RecursoNaoEncontradoException;
import com.caue.bancodigital.exception.SaldoInsuficienteException;
import com.caue.bancodigital.exception.ValidacaoException;
import com.caue.bancodigital.factory.ContaFactory;
import com.caue.bancodigital.model.Cliente;
import com.caue.bancodigital.model.ClienteRepository;
import com.caue.bancodigital.model.Conta;
import com.caue.bancodigital.model.ContaRepository;
import com.caue.bancodigital.model.Notificacao;
import com.caue.bancodigital.model.NotificacaoRepository;
import com.caue.bancodigital.model.TipoConta;
import com.caue.bancodigital.model.TipoTransacao;
import com.caue.bancodigital.model.Transacao;
import com.caue.bancodigital.model.TransacaoRepository;
import com.caue.bancodigital.service.ContaService;

/**
 * Implementação da estratégia {@link ContaService}. Regras de saldo são
 * protegidas por {@link Transactional}, e a transferência publica um evento
 * de domínio desacoplando a notificação do fluxo principal.
 */
@Service
public class ContaServiceImpl implements ContaService {

	private final ContaRepository contaRepository;
	private final TransacaoRepository transacaoRepository;
	private final NotificacaoRepository notificacaoRepository;
	private final ClienteRepository clienteRepository;
	private final ContaFactory contaFactory;
	private final ApplicationEventPublisher eventPublisher;

	public ContaServiceImpl(ContaRepository contaRepository, TransacaoRepository transacaoRepository,
			NotificacaoRepository notificacaoRepository, ClienteRepository clienteRepository,
			ContaFactory contaFactory, ApplicationEventPublisher eventPublisher) {
		this.contaRepository = contaRepository;
		this.transacaoRepository = transacaoRepository;
		this.notificacaoRepository = notificacaoRepository;
		this.clienteRepository = clienteRepository;
		this.contaFactory = contaFactory;
		this.eventPublisher = eventPublisher;
	}

	@Override
	public Conta abrirConta(Long clienteId, TipoConta tipo) {
		Cliente cliente = clienteRepository.findById(clienteId)
				.orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado: " + clienteId));
		Conta conta = contaFactory.criarConta(cliente, tipo);
		return contaRepository.save(conta);
	}

	@Override
	public Conta buscarPorNumero(String numero) {
		return contaRepository.findByNumero(numero)
				.orElseThrow(() -> new RecursoNaoEncontradoException("Conta não encontrada: " + numero));
	}

	@Override
	public List<Transacao> extrato(String numeroConta) {
		Conta conta = buscarPorNumero(numeroConta);
		return transacaoRepository.findByContaOrContaDestinoOrderByDataHoraDesc(conta, conta);
	}

	@Override
	public Conta depositar(String numeroConta, BigDecimal valor) {
		Conta conta = buscarPorNumero(numeroConta);
		conta.setSaldo(conta.getSaldo().add(valor));
		registrarTransacao(conta, null, TipoTransacao.DEPOSITO, valor, "Depósito");
		return contaRepository.save(conta);
	}

	@Override
	public Conta sacar(String numeroConta, BigDecimal valor) {
		Conta conta = buscarPorNumero(numeroConta);
		validarSaldoSuficiente(conta, valor);
		conta.setSaldo(conta.getSaldo().subtract(valor));
		registrarTransacao(conta, null, TipoTransacao.SAQUE, valor, "Saque");
		return contaRepository.save(conta);
	}

	@Override
	@Transactional
	public void transferir(String contaOrigem, String contaDestino, BigDecimal valor) {
		if (contaOrigem.equals(contaDestino)) {
			throw new ValidacaoException(
					"Conta de origem e destino devem ser diferentes");
		}
		Conta origem = buscarPorNumero(contaOrigem);
		Conta destino = buscarPorNumero(contaDestino);
		validarSaldoSuficiente(origem, valor);

		origem.setSaldo(origem.getSaldo().subtract(valor));
		destino.setSaldo(destino.getSaldo().add(valor));
		contaRepository.save(origem);
		contaRepository.save(destino);

		registrarTransacao(origem, destino, TipoTransacao.TRANSFERENCIA, valor,
				"Transferência para " + contaDestino);

		eventPublisher.publishEvent(new TransferenciaRealizadaEvent(contaOrigem, contaDestino, valor));
	}

	@Override
	public List<Notificacao> listarNotificacoes() {
		return StreamSupport.stream(notificacaoRepository.findAll().spliterator(), false).toList();
	}

	private void validarSaldoSuficiente(Conta conta, BigDecimal valor) {
		if (conta.getSaldo().compareTo(valor) < 0) {
			throw new SaldoInsuficienteException(
					"Saldo insuficiente na conta " + conta.getNumero());
		}
	}

	private void registrarTransacao(Conta conta, Conta contaDestino, TipoTransacao tipo,
			BigDecimal valor, String descricao) {
		Transacao transacao = new Transacao();
		transacao.setConta(conta);
		transacao.setContaDestino(contaDestino);
		transacao.setTipo(tipo);
		transacao.setValor(valor);
		transacao.setDescricao(descricao);
		transacao.setDataHora(LocalDateTime.now());
		transacaoRepository.save(transacao);
	}

}
