package com.caue.bancodigital.service;

import java.math.BigDecimal;
import java.util.List;

import com.caue.bancodigital.model.Conta;
import com.caue.bancodigital.model.Notificacao;
import com.caue.bancodigital.model.TipoConta;
import com.caue.bancodigital.model.Transacao;

public interface ContaService {

	Conta abrirConta(Long clienteId, TipoConta tipo);

	Conta buscarPorNumero(String numero);

	List<Transacao> extrato(String numeroConta);

	Conta depositar(String numeroConta, BigDecimal valor);

	Conta sacar(String numeroConta, BigDecimal valor);

	void transferir(String contaOrigem, String contaDestino, BigDecimal valor);

	List<Notificacao> listarNotificacoes();

}
