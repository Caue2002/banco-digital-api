# Banco Digital API

API REST de um banco digital feita com Spring Boot 3.5, desenvolvida como entrega do desafio de Design Patterns da DIO. O projeto aplica padroes de projeto classicos do GoF em um dominio real de contas, transacoes e notificacoes, alem de integracao com uma API externa e boas praticas de desenvolvimento.

Demo ao vivo: https://banco-digital-api-u919.onrender.com/swagger-ui/index.html

Obs: o Render free tier dorme apos inatividade, entao a primeira requisicao pode demorar alguns segundos para responder.

## Padroes aplicados

Singleton aparece nos beans gerenciados pelo container Spring, como services, repositories e controllers, garantindo uma unica instancia de cada componente. Strategy esta nas interfaces ClienteService e ContaService, que permitem trocar a implementacao sem afetar quem consome. Facade e o papel dos controllers REST, que escondem a complexidade do JPA, do banco de dados e da API ViaCEP atras de endpoints simples.

Chain of Responsibility foi implementado na validacao de clientes: cada regra, como endereco obrigatorio, nome preenchido e CEP valido, e um elo independente que delega para o proximo, e novas regras podem ser adicionadas sem mexer no servico. Factory aparece na ContaFactory, que cria ContaCorrente ou ContaPoupanca conforme o tipo solicitado, usando heranca SINGLE_TABLE no JPA. Observer e usado nas transferencias: o servico publica um evento de dominio e o NotificacaoListener reage gravando uma notificacao, sem acoplamento entre os dois. Por fim, o padrao Repository fica por conta do Spring Data JPA nos repositorios de cliente, conta, transacao e notificacao.

## Funcionalidades

Na parte de clientes ha CRUD completo com validacao encadeada e resolucao automatica de endereco via ViaCEP, com cache por CEP para nao consultar a API externa repetidamente. Na parte bancaria e possivel abrir conta corrente ou poupanca, fazer depositos, saques e transferencias entre contas com controle transacional, consultar o extrato e listar as notificacoes geradas a cada transferencia. Operacoes sem saldo suficiente retornam erro HTTP 422, e todo o tratamento de excecoes e centralizado com respostas padronizadas.

Em termos de qualidade, o projeto usa Bean Validation nos DTOs e entidades, injecao de dependencia via construtor, Swagger para documentacao interativa da API e testes cobrindo desde a cadeia de validacao ate os endpoints REST. A integracao continua e feita pelo GitHub Actions, que roda a suite de testes a cada push.

## Como executar

A forma mais simples e rodar com H2 em memoria, sem configuracao nenhuma:

./mvnw spring-boot:run

Para usar PostgreSQL, basta subir o docker compose e ativar o profile docker:

./mvnw spring-boot:run -Dspring-boot.run.profiles=docker

A aplicacao sobe na porta 8080, com Swagger UI em /swagger-ui/index.html e console H2 em /h2-console quando o profile padrao esta ativo.

## Exemplo de fluxo

Primeiro cadastre um cliente informando o CEP, que sera resolvido automaticamente no ViaCEP:

curl -X POST localhost:8080/clientes -H "Content-Type: application/json" -d '{"nome":"Maria Silva","endereco":{"cep":"01310-100"}}'

Depois abra uma conta corrente usando o id do cliente retornado:

curl -X POST localhost:8080/contas -H "Content-Type: application/json" -d '{"clienteId":1,"tipo":"CORRENTE"}'

Com o numero da conta em maos, faca um deposito, consulte o extrato e liste as notificacoes:

curl -X POST localhost:8080/contas/CC-0001/depositos -H "Content-Type: application/json" -d '{"valor":500.00}'

curl localhost:8080/contas/CC-0001/extrato

curl localhost:8080/contas/notificacoes

## Testes

./mvnw test

A suite tem 18 testes, incluindo testes unitarios da cadeia de validacao, testes de integracao do servico de contas com SpringBootTest e testes de controller com MockMvc.

## Stack

Java 17, Spring Boot 3.5 com Web, Data JPA e Validation, Spring Cloud OpenFeign para o ViaCEP, Springdoc para o Swagger, PostgreSQL no profile docker e H2 em memoria como padrao, alem de Maven Wrapper, Docker e GitHub Actions.
