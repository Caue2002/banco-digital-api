package com.caue.bancodigital.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Evento de domínio publicado quando uma transferência entre contas é
 * concluída. Consumidores podem reagir sem acoplamento ao serviço.
 */
public class TransferenciaRealizadaEvent {

	private final String contaOrigem;
	private final String contaDestino;
	private final BigDecimal valor;
	private final LocalDateTime dataHora;

	public TransferenciaRealizadaEvent(String contaOrigem, String contaDestino, BigDecimal valor) {
		this.contaOrigem = contaOrigem;
		this.contaDestino = contaDestino;
		this.valor = valor;
		this.dataHora = LocalDateTime.now();
	}

	public String getContaOrigem() {
		return contaOrigem;
	}

	public String getContaDestino() {
		return contaDestino;
	}

	public BigDecimal getValor() {
		return valor;
	}

	public LocalDateTime getDataHora() {
		return dataHora;
	}

}
