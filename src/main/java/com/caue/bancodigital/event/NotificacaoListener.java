package com.caue.bancodigital.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.caue.bancodigital.model.Notificacao;
import com.caue.bancodigital.model.NotificacaoRepository;

/**
 * <b>Observer</b>: reage ao evento {@link TransferenciaRealizadaEvent}
 * registrando uma notificação persistida. Novos observadores podem ser
 * adicionados simplesmente criando novos listeners — sem alterar o código
 * que publica o evento.
 */
@Component
public class NotificacaoListener {

	private static final Logger log = LoggerFactory.getLogger(NotificacaoListener.class);

	private final NotificacaoRepository notificacaoRepository;

	public NotificacaoListener(NotificacaoRepository notificacaoRepository) {
		this.notificacaoRepository = notificacaoRepository;
	}

	@EventListener
	@Transactional
	public void onTransferenciaRealizada(TransferenciaRealizadaEvent evento) {
		Notificacao notificacao = new Notificacao();
		notificacao.setMensagem(String.format(
				"Transferência de R$ %s realizada da conta %s para a conta %s",
				evento.getValor(), evento.getContaOrigem(), evento.getContaDestino()));
		notificacao.setDataHora(evento.getDataHora());
		notificacaoRepository.save(notificacao);
		log.info("Notificação registrada: {}", notificacao.getMensagem());
	}

}
