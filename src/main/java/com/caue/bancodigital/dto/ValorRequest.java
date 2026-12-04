package com.caue.bancodigital.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ValorRequest(
		@NotNull(message = "Valor é obrigatório")
		@Positive(message = "Valor deve ser maior que zero")
		BigDecimal valor) {
}
