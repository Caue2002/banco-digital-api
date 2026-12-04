package com.caue.bancodigital.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.caue.bancodigital.dto.AbrirContaRequest;
import com.caue.bancodigital.dto.TransferenciaRequest;
import com.caue.bancodigital.dto.ValorRequest;
import com.caue.bancodigital.model.Conta;
import com.caue.bancodigital.model.Notificacao;
import com.caue.bancodigital.model.Transacao;
import com.caue.bancodigital.service.ContaService;

/**
 * Endpoints do domínio bancário: contas, extrato e transferências.
 */
@RestController
@RequestMapping("contas")
@Tag(name = "Contas", description = "Operações bancárias: contas, extrato e transferências")
public class ContaRestController {

	private final ContaService contaService;

	public ContaRestController(ContaService contaService) {
		this.contaService = contaService;
	}

	@PostMapping
	@Operation(summary = "Abre uma nova conta para um cliente")
	public ResponseEntity<Conta> abrirConta(@Valid @RequestBody AbrirContaRequest request) {
		Conta conta = contaService.abrirConta(request.clienteId(), request.tipo());
		return ResponseEntity.status(HttpStatus.CREATED).body(conta);
	}

	@GetMapping("/{numero}")
	@Operation(summary = "Consulta uma conta pelo número")
	public ResponseEntity<Conta> buscarPorNumero(@PathVariable String numero) {
		return ResponseEntity.ok(contaService.buscarPorNumero(numero));
	}

	@GetMapping("/{numero}/extrato")
	@Operation(summary = "Lista as transações de uma conta")
	public ResponseEntity<List<Transacao>> extrato(@PathVariable String numero) {
		return ResponseEntity.ok(contaService.extrato(numero));
	}

	@PostMapping("/{numero}/depositos")
	@Operation(summary = "Realiza um depósito")
	public ResponseEntity<Conta> depositar(@PathVariable String numero,
			@Valid @RequestBody ValorRequest request) {
		return ResponseEntity.ok(contaService.depositar(numero, request.valor()));
	}

	@PostMapping("/{numero}/saques")
	@Operation(summary = "Realiza um saque")
	public ResponseEntity<Conta> sacar(@PathVariable String numero,
			@Valid @RequestBody ValorRequest request) {
		return ResponseEntity.ok(contaService.sacar(numero, request.valor()));
	}

	@PostMapping("/transferencias")
	@Operation(summary = "Transfere valor entre contas")
	public ResponseEntity<Void> transferir(@Valid @RequestBody TransferenciaRequest request) {
		contaService.transferir(request.contaOrigem(), request.contaDestino(), request.valor());
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/notificacoes")
	@Operation(summary = "Lista notificações de transferências realizadas")
	public ResponseEntity<List<Notificacao>> notificacoes() {
		return ResponseEntity.ok(contaService.listarNotificacoes());
	}

}
