package com.caue.bancodigital.model;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransacaoRepository extends CrudRepository<Transacao, Long> {

	List<Transacao> findByContaOrContaDestinoOrderByDataHoraDesc(Conta conta, Conta contaDestino);

}
