package com.caue.bancodigital.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.caue.bancodigital.exception.RecursoNaoEncontradoException;
import com.caue.bancodigital.model.Cliente;
import com.caue.bancodigital.model.Endereco;
import com.caue.bancodigital.service.ClienteService;

@WebMvcTest(ClienteRestController.class)
class ClienteRestControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ClienteService clienteService;

	private Cliente cliente() {
		Cliente cliente = new Cliente();
		cliente.setId(1L);
		cliente.setNome("Maria Silva");
		Endereco endereco = new Endereco();
		endereco.setCep("01310100");
		cliente.setEndereco(endereco);
		return cliente;
	}

	@Test
	void deveListarClientes() throws Exception {
		when(clienteService.buscarTodos()).thenReturn(List.of(cliente()));

		mockMvc.perform(get("/clientes"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].nome").value("Maria Silva"));
	}

	@Test
	void deveRetornar404QuandoClienteNaoExiste() throws Exception {
		when(clienteService.buscarPorId(99L))
				.thenThrow(new RecursoNaoEncontradoException("Cliente não encontrado: 99"));

		mockMvc.perform(get("/clientes/99"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.mensagem").value("Cliente não encontrado: 99"));
	}

	@Test
	void deveCriarClienteComStatus201() throws Exception {
		Cliente cliente = cliente();
		when(clienteService.inserir(any(Cliente.class))).thenReturn(cliente);

		String body = "{\"nome\":\"Maria Silva\",\"endereco\":{\"cep\":\"01310100\"}}";

		mockMvc.perform(post("/clientes")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(1));
	}

	@Test
	void deveRejeitarClienteSemNome() throws Exception {
		String body = "{\"nome\":\"\",\"endereco\":{\"cep\":\"01310100\"}}";

		mockMvc.perform(post("/clientes")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isBadRequest());
	}

	@Test
	void deveAtualizarCliente() throws Exception {
		Cliente cliente = cliente();
		cliente.setNome("Maria Souza");
		when(clienteService.atualizar(eq(1L), any(Cliente.class))).thenReturn(cliente);

		String body = "{\"nome\":\"Maria Souza\",\"endereco\":{\"cep\":\"01310100\"}}";

		mockMvc.perform(put("/clientes/1")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nome").value("Maria Souza"));
	}

	@Test
	void deveDeletarClienteCom204() throws Exception {
		mockMvc.perform(delete("/clientes/1"))
				.andExpect(status().isNoContent());
	}

}
