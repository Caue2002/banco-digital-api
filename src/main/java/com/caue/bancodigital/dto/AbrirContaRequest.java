package com.caue.bancodigital.dto;

import com.caue.bancodigital.model.TipoConta;

public record AbrirContaRequest(Long clienteId, TipoConta tipo) {
}
