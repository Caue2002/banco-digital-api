package com.caue.bancodigital.service.impl;

import org.springframework.stereotype.Service;

import com.caue.bancodigital.exception.RecursoNaoEncontradoException;
import com.caue.bancodigital.model.Cliente;
import com.caue.bancodigital.model.ClienteRepository;
import com.caue.bancodigital.model.Endereco;
import com.caue.bancodigital.model.EnderecoRepository;
import com.caue.bancodigital.service.ClienteService;
import com.caue.bancodigital.service.ViaCepService;
import com.caue.bancodigital.validation.ClienteValidationChain;

/**
 * Implementação da <b>Strategy</b> {@link ClienteService}, a qual pode ser
 * injetada pelo Spring (via construtor). Com isso, como essa classe é um
 * {@link Service}, ela será tratada como um <b>Singleton</b>.
 *
 * @author falvojr
 */
@Service
public class ClienteServiceImpl implements ClienteService {

	// Singleton: bean único gerenciado pelo container Spring.
	private final ClienteRepository clienteRepository;
	private final EnderecoRepository enderecoRepository;
	private final ViaCepService viaCepService;
	private final ClienteValidationChain validationChain;

	public ClienteServiceImpl(ClienteRepository clienteRepository, EnderecoRepository enderecoRepository,
			ViaCepService viaCepService, ClienteValidationChain validationChain) {
		this.clienteRepository = clienteRepository;
		this.enderecoRepository = enderecoRepository;
		this.viaCepService = viaCepService;
		this.validationChain = validationChain;
	}

	// Strategy: Implementar os métodos definidos na interface.
	// Facade: Abstrair integrações com subsistemas, provendo uma interface simples.

	@Override
	public Iterable<Cliente> buscarTodos() {
		return clienteRepository.findAll();
	}

	@Override
	public Cliente buscarPorId(Long id) {
		return clienteRepository.findById(id)
				.orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado: " + id));
	}

	@Override
	public Cliente inserir(Cliente cliente) {
		validationChain.validate(cliente);
		return salvarClienteComCep(cliente);
	}

	@Override
	public Cliente atualizar(Long id, Cliente cliente) {
		buscarPorId(id); // garante que o cliente existe (lança 404 caso contrário)
		validationChain.validate(cliente);
		cliente.setId(id);
		return salvarClienteComCep(cliente);
	}

	@Override
	public void deletar(Long id) {
		buscarPorId(id); // garante que o cliente existe (lança 404 caso contrário)
		clienteRepository.deleteById(id);
	}

	private Cliente salvarClienteComCep(Cliente cliente) {
		// Verificar se o Endereco do Cliente já existe (pelo CEP).
		String cep = normalizarCep(cliente.getEndereco().getCep());
		cliente.getEndereco().setCep(cep);
		Endereco endereco = enderecoRepository.findById(cep).orElseGet(() -> {
			// Caso não exista, integrar com o ViaCEP e persistir o retorno.
			Endereco novoEndereco = viaCepService.consultarCep(cep);
			if (novoEndereco.getCep() == null || "true".equalsIgnoreCase(novoEndereco.getErro())) {
				throw new RecursoNaoEncontradoException("CEP não encontrado na base do ViaCEP: " + cep);
			}
			novoEndereco.setCep(cep); // padroniza o CEP para dígitos (chave primária)
			enderecoRepository.save(novoEndereco);
			return novoEndereco;
		});
		cliente.setEndereco(endereco);
		// Inserir/Atualizar Cliente, vinculando o Endereco (novo ou existente).
		return clienteRepository.save(cliente);
	}

	private String normalizarCep(String cep) {
		return cep.replaceAll("\\D", "");
	}

}
