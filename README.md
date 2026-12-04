# Banco Digital API

API REST de um banco digital desenvolvida com **Spring Boot 3.5**, criada como
entrega do desafio de **Design Patterns (GoF)**. O projeto aplica padrões de
projeto clássicos em um domínio real — contas, transações e notificações —
além de integrações externas (ViaCEP) e boas práticas de API.

![CI](https://github.com/Caue2002/banco-digital-api/actions/workflows/ci.yml/badge.svg)

**Demo ao vivo:** https://banco-digital-api-u919.onrender.com/swagger-ui/index.html
*(Render free tier — a primeira requisição após inatividade pode demorar ~30s)*

## Padrões de projeto aplicados

| Padrão | Implementação |
|---|---|
| **Singleton** | Beans gerenciados pelo container Spring (`@Service`, `@Repository`, `@RestController`, `@Component`) — uma única instância por componente. |
| **Strategy** | Interface `ClienteService`/`ContaService` com implementações injetadas via construtor — estratégias intercambiáveis. |
| **Facade** | Controllers REST abstraem a complexidade de JPA, H2/Postgres e da API ViaCEP (OpenFeign) em uma interface simples. |
| **Chain of Responsibility** | `ClienteValidationChain`: cada regra de validação (endereço, nome, CEP) é um elo independente que delega ao próximo. Novas regras entram sem alterar o serviço. |
| **Factory** | `ContaFactory` cria `ContaCorrente` ou `ContaPoupanca` conforme o `TipoConta`, gerando agência e número — o cliente não conhece as classes concretas. Herança `SINGLE_TABLE` no JPA. |
| **Observer** | `TransferenciaRealizadaEvent` publicado pelo `ContaServiceImpl`; `NotificacaoListener` reage persistindo uma notificação — novos observadores são adicionados sem tocar no emissor. |
| **Repository** | Spring Data JPA isola o acesso a dados (`ClienteRepository`, `ContaRepository`, `TransacaoRepository`, `NotificacaoRepository`). |

## Funcionalidades

### Clientes
- CRUD completo com validação encadeada (Chain of Responsibility)
- Resolução automática de endereço via **ViaCEP** (OpenFeign) com cache por CEP

### Contas e transações
- Abertura de conta corrente ou poupança (Factory)
- Depósito, saque e transferência entre contas (`@Transactional`)
- Extrato por conta
- Notificação automática a cada transferência (Observer + Spring Events)
- Validação de saldo com erro HTTP 422 dedicado

### Qualidade
- Bean Validation (`@NotBlank`, `@Positive`, `@Pattern`) em DTOs e entidades
- Tratamento centralizado de exceções com respostas padronizadas
- Testes: unitários (cadeia de validação), integração (`@SpringBootTest`) e controller (`@WebMvcTest` + MockMvc)
- CI com GitHub Actions rodando os testes a cada push

## Como executar

### Opção 1 — H2 em memória (padrão, zero configuração)

```bash
./mvnw spring-boot:run
```

### Opção 2 — PostgreSQL via Docker

```bash
docker compose up -d
./mvnw spring-boot:run -Dspring-boot.run.profiles=docker
```

- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui/index.html
- Console H2 (profile padrão): http://localhost:8080/h2-console

## Exemplo de fluxo

```bash
# 1. Cadastra cliente (endereço resolvido via ViaCEP)
curl -X POST localhost:8080/clientes \
  -H "Content-Type: application/json" \
  -d '{"nome":"Maria Silva","endereco":{"cep":"01310-100"}}'

# 2. Abre conta corrente (anote o "numero" retornado, ex: CC-0001)
curl -X POST localhost:8080/contas \
  -H "Content-Type: application/json" \
  -d '{"clienteId":1,"tipo":"CORRENTE"}'

# 3. Depósito
curl -X POST localhost:8080/contas/CC-0001/depositos \
  -H "Content-Type: application/json" \
  -d '{"valor":500.00}'

# 4. Extrato
curl localhost:8080/contas/CC-0001/extrato

# 5. Notificações de transferências
curl localhost:8080/contas/notificacoes
```

## Testes

```bash
./mvnw test
```

São 18 testes cobrindo a cadeia de validação, o serviço de contas
(depósito/saque/transferência/notificação) e os endpoints REST.

## Stack

- Java 17 · Spring Boot 3.5 (Web, Data JPA, Validation)
- Spring Cloud OpenFeign · Springdoc OpenAPI (Swagger)
- PostgreSQL (profile docker) / H2 (profile padrão)
- Maven Wrapper · GitHub Actions
