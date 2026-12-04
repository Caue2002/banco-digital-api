package com.caue.bancodigital.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TransferenciaRequest(
		@NotBlank(message = "Conta de origem é obrigatória")
		String contaOrigem,
		@NotBlank(message = "Conta de destino é obrigatória")
		String contaDestino,
		@NotNull(message = "Valor é obrigatório")
		@Positive(message = "Valor deve ser maior que zero")
		BigDecimal valor) {
}
