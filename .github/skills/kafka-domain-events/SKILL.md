---
name: kafka-domain-events
description: Orienta a implementação futura de eventos de domínio assíncronos com Apache Kafka no Employee Management, incluindo EmployeeCreatedEvent, EmployeeStatusChangedEvent, consumidores internos, logs e histórico persistido.
---

# Skill: eventos de domínio assíncronos com Kafka

Use esta skill quando houver solicitação explícita para implementar ou alterar comunicação assíncrona via Kafka neste projeto. **Criar ou consultar esta skill não implementa automaticamente a integração.**

## Escopo

- Esta skill documenta os requisitos e orienta uma implementação futura; não adicione dependências, código, arquivos de configuração, tópicos ou infraestrutura Kafka sem uma solicitação explícita de implementação.
- Quando a implementação for solicitada, implemente os requisitos abaixo no projeto existente, preservando a arquitetura hexagonal e os princípios SOLID.
- Não implemente configuração de outros brokers ou bancos de dados como parte desta skill.

## Requisitos funcionais

1. Após a criação bem-sucedida de um colaborador, publicar `EmployeeCreatedEvent`.
2. Ao inativar um colaborador por uma transição real de ativo para inativo, publicar `EmployeeStatusChangedEvent`.
3. Criar consumidores internos Kafka para ambos os eventos que:
   - emitam logs customizados estruturados;
   - persistam um registro na tabela de histórico `employee_events`.
4. Não emitir evento de inativação se o colaborador já estiver inativo ou se a operação falhar.
5. O processamento do consumidor deve ser assíncrono e não deve fazer a chamada HTTP aguardar o consumidor.
6. Preservar o comportamento atual da API quando possível; se uma operação existente de exclusão precisar passar a representar inativação, documente a mudança e seus efeitos.

## Arquitetura hexagonal e SOLID

- Domínio e casos de uso não devem importar Kafka, Spring Kafka, JPA, serializadores ou tipos específicos da infraestrutura.
- Defina eventos simples e imutáveis na camada de domínio/aplicação, com os dados mínimos necessários.
- Casos de uso dependem de ports de saída, como `EmployeeEventOutboxPort` ou `DomainEventPublisherPort`, e não de `KafkaTemplate`.
- Controllers não publicam mensagens diretamente.
- Produtores Kafka implementam ports de saída em adaptadores de infraestrutura, por exemplo `adapter/out/messaging`.
- Consumidores Kafka são adaptadores de entrada, por exemplo `adapter/in/messaging`; devem validar/traduzir mensagens e delegar persistência por um port de saída.
- Persistência de `employee_events` fica isolada em um adaptador de persistência. Consumidores não acessam repositórios Spring Data diretamente.
- Separe publicação, consumo, logs, persistência de histórico e regras de negócio em responsabilidades coesas.
- Use injeção por construtor, dependências explícitas, SRP e DIP. Não introduza dependências de infraestrutura no domínio.

## Contratos de evento

Eventos devem ser versionáveis e conter metadados consistentes, sem serializar entidades JPA ou objetos de request.

`EmployeeCreatedEvent` deve conter no mínimo:

- `eventId` único;
- `eventType` e `eventVersion`;
- `occurredAt` em UTC;
- `employeeId`.

`EmployeeStatusChangedEvent` deve conter no mínimo:

- `eventId` único;
- `eventType` e `eventVersion`;
- `occurredAt` em UTC;
- `employeeId`;
- `previousStatus` e `newStatus`.

Use `employeeId` como chave da mensagem Kafka para manter ordenação por colaborador. Evite dados pessoais no payload; não envie nome, e-mail ou entidade completa se o consumidor puder operar apenas com identificadores e metadados mínimos.

## Consistência entre banco e Kafka

- Evite dual-write ingênuo, isto é, gravar no banco e publicar depois sem mecanismo de coordenação, ou publicar antes do commit. Uma falha entre operações pode deixar dados inconsistentes.
- Prefira Transactional Outbox: persista a alteração do colaborador e o evento pendente na mesma transação local; um publicador separado envia os pendentes ao Kafka e os marca como publicados após confirmação do broker.
- Se outbox não for implementada, explique claramente a limitação de entrega e não alegue atomicidade ou entrega garantida.
- Não alegue transação distribuída atômica entre banco e Kafka sem configuração específica e justificativa técnica.
- Gere o evento somente após validações e transição de domínio bem-sucedidas.

## Kafka: configuração e operação

- Use nomes estáveis e explícitos, por exemplo `employee.created.v1` e `employee.status-changed.v1`; documente os nomes adotados.
- Externalize bootstrap servers, tópicos, consumer group e parâmetros operacionais pela configuração do projeto/ambiente. Não hardcode endereços de produção nem versione credenciais.
- Configure serializers/deserializers com formatos e tipos restritos; não habilite desserialização irrestrita de classes.
- Configure um consumer group estável, confirmação de offsets após processamento durável, timeouts e política de retry com backoff.
- Configure Dead Letter Topic para mensagens inválidas ou não processáveis após retries limitados; documente monitoramento e reprocessamento.
- Avalie cuidadosamente a política de offset reset; não escolha `earliest` sem considerar retenção, volume e consequências de reprocessamento.
- Não use IDs de colaboradores como tags de métricas de alta cardinalidade.

## Histórico `employee_events`

Armazene um registro imutável por evento consumido com, no mínimo:

- identificador próprio;
- `event_id` único para deduplicação;
- `employee_id`;
- `event_type` e versão;
- status anterior e novo para alteração de status;
- horário de ocorrência e horário de consumo;
- metadados de auditoria não sensíveis necessários.

Regras de persistência:

- Acesse o armazenamento por um port de saída implementado pelo adaptador de persistência.
- Aplique restrição única em `event_id`.
- Persista o histórico antes de confirmar o offset Kafka.
- Trate reentregas de forma idempotente: evento já persistido não deve criar novo registro nem repetir efeitos.
- Não armazene payload bruto ou dados pessoais sem justificativa e política de retenção.
- Se o projeto adotar ferramenta de migração, crie schema por migração versionada; não dependa de alterações manuais.

## Logs e falhas

- Em sucesso e falha, registre logs estruturados com `eventType`, `eventId`, `employeeId`, nome do consumidor/consumer group, resultado e duração, quando disponível.
- Inclua `traceId` ou correlation ID se houver suporte no projeto.
- Use mensagens identificáveis, como `employee.event.consumed`, `employee.event.persisted` e `employee.event.failed`.
- Não registre payload completo, e-mail, credenciais, tokens ou dados sensíveis.
- Faça retry limitado com backoff para falhas transitórias; após falhas permanentes, encaminhe para DLT conforme política configurada.
- Não descarte mensagens silenciosamente nem confirme offsets antes do processamento durável.

## Testes

- Testes unitários verificam publicação após criação e transição ACTIVE -> INACTIVE, e ausência de publicação em caso de falha ou transição repetida.
- Testes cobrem contratos/versionamento e conversão de payload.
- Testes dos consumidores verificam persistência, logs relevantes, idempotência para `eventId` duplicado, retry e falha.
- Verifique que o histórico é persistido antes do ack do offset.
- Testes de integração devem usar broker de teste aprovado pelo projeto, como Testcontainers quando disponível. Não declare integração real se somente mocks foram executados.
- Execute `mvn test` quando houver implementação e reporte resultados e limitações, inclusive ausência de broker ou Docker.

## Critérios de aceite para uma implementação futura

- `EmployeeCreatedEvent` é publicado após criação bem-sucedida.
- `EmployeeStatusChangedEvent` é publicado somente na inativação real do colaborador.
- Consumidores internos processam os eventos, escrevem logs customizados e atualizam `employee_events`.
- Kafka está isolado em adaptadores; domínio e aplicação dependem de abstrações.
- Histórico e consumidores são idempotentes, com política de retry/DLT documentada.
- A estratégia de consistência banco/Kafka está implementada ou suas limitações estão claramente declaradas.
- Configurações e segredos não ficam hardcoded ou versionados.
- Nenhuma integração Kafka é aplicada apenas pela criação ou leitura desta skill.
