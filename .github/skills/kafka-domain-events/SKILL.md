---
name: kafka-domain-events
description: Orienta a implementação de eventos assíncronos de domínio com Apache Kafka no Employee Management, incluindo EmployeeCreatedEvent, EmployeeStatusChangedEvent, consumidores internos, logs e histórico persistido.
---

# Skill: eventos de domínio assíncronos com Kafka

Use esta skill quando a tarefa solicitar implementar ou alterar comunicação assíncrona via Kafka neste projeto.

## Requisitos funcionais obrigatórios

1. Ao criar um colaborador com sucesso, publicar `EmployeeCreatedEvent`.
2. Ao inativar um colaborador por uma transição real de status ativo para inativo, publicar `EmployeeStatusChangedEvent`.
3. Criar consumidores internos Kafka para ambos os eventos que:
   - registrem logs customizados estruturados;
   - persistam um registro na tabela de histórico `employee_events`.
4. Não publicar evento de inativação se o colaborador já estiver inativo ou se a operação falhar.
5. A publicação deve ocorrer como consequência do caso de uso bem-sucedido, sem transformar chamada HTTP em espera pelo processamento do consumidor.

## Arquitetura hexagonal e SOLID

- O domínio não importa Kafka, Spring, JPA, serializadores, headers ou tipos de infraestrutura.
- Eventos de domínio e regras de transição ficam no domínio ou na aplicação, em tipos simples e imutáveis.
- Casos de uso dependem de portas de saída, por exemplo `DomainEventPublisherPort` e `EmployeeEventHistoryPort`.
- Controllers não publicam mensagens diretamente e não dependem de `KafkaTemplate`.
- Produtores Kafka implementam ports de saída em um adaptador de saída de mensageria, como `adapter/out/messaging`.
- Consumidores Kafka são adaptadores de entrada em `adapter/in/messaging`; eles traduzem mensagens para chamadas de aplicação e não contêm regras de negócio.
- Persistência do histórico fica atrás de port de saída e adaptador de persistência. O consumidor não deve acessar repositórios Spring Data diretamente.
- Separe responsabilidades: criação/transição de status, publicação, consumo, logs e persistência não devem ser concentrados em uma classe.
- Dependências devem apontar para abstrações; use injeção por construtor.

## Eventos

Defina payloads versionáveis e independentes do framework.

`EmployeeCreatedEvent` deve carregar no mínimo:

- `eventId` único;
- `eventType` e `eventVersion`;
- `occurredAt` UTC;
- `employeeId`;
- dados mínimos necessários para o consumidor, sem dados pessoais desnecessários.

`EmployeeStatusChangedEvent` deve carregar no mínimo:

- `eventId` único;
- `eventType` e `eventVersion`;
- `occurredAt` UTC;
- `employeeId`;
- `previousStatus` e `newStatus`.

Use `employeeId` como chave Kafka para manter ordenação por colaborador. Não inclua e-mail, nome completo ou outros dados pessoais se o consumidor puder operar com identificadores e metadados mínimos. Não serialize entidades JPA nem objetos de request HTTP.

## Consistência entre banco e Kafka

- Evite o dual-write ingênuo (commit no banco seguido de envio Kafka, ou envio Kafka seguido de commit): uma falha entre as duas operações causa inconsistência.
- Prefira o padrão Transactional Outbox: grave a alteração do colaborador e o evento pendente na mesma transação local; um publicador separado envia os eventos pendentes ao Kafka e os marca como publicados.
- Se o projeto ainda não tiver suporte a outbox e a tarefa não autorizar sua implementação, documente explicitamente a limitação e proponha-a; não alegue entrega garantida ou atomicidade sem mecanismo implementado.
- Não tente abrir uma única transação JPA que prometa atomicidade distribuída entre o banco e Kafka sem configuração e justificativa específicas.
- Garanta que evento só seja gerado após validação e conclusão da operação de domínio.

## Tópicos e configuração

- Use tópicos explícitos e nomes estáveis, por exemplo `employee.created.v1` e `employee.status-changed.v1`; documente nomes finais.
- Externalize bootstrap servers, nomes dos tópicos e configurações operacionais via configuração Spring/environment, nunca hardcode endereços de produção.
- Não versione credenciais Kafka. Use secrets/configuração segura em ambientes compartilhados.
- Configure serializers/deserializers com tipos confiáveis estritos e tratamento de payload inválido; não habilite desserialização irrestrita de classes.
- Configure consumer group estável, offsets e política de retry de acordo com o ambiente.
- Evite configurar `auto.offset.reset=earliest` sem avaliar efeitos em reprocessamento e volume.
- Use timeouts, retry com backoff e Dead Letter Topic para mensagens não processáveis; documente como reprocessar DLQ.
- Métricas/logs não devem usar IDs de colaboradores como tags de alta cardinalidade.

## Histórico `employee_events`

Armazene um registro imutável por evento consumido com, no mínimo:

- identificador próprio;
- `event_id` único para deduplicação;
- `employee_id`;
- `event_type` e versão;
- status anterior e novo quando se tratar de mudança de status;
- instante de ocorrência do evento e instante de consumo;
- metadados não sensíveis necessários para auditoria.

Regras:

- Persistir histórico por um port de saída e adaptador JPA.
- Criar uma restrição única sobre `event_id` para idempotência.
- O consumidor só deve confirmar o offset após persistência bem-sucedida (ou após a mensagem ter sido tratada conforme política de DLQ).
- Reentrega do mesmo evento não pode criar histórico duplicado nem efeitos duplicados.
- Não armazenar payload bruto ou dados pessoais sem justificativa e política de retenção.
- Criar/atualizar schema por migração versionada quando o projeto usar ferramenta de migração; não depender de alteração manual no banco.

## Logs customizados

Cada consumidor deve emitir logs estruturados para sucesso e falha, com contexto estável:

- `eventType`, `eventId`, `employeeId`;
- `consumerGroup` ou nome do consumidor;
- resultado do processamento e duração;
- `traceId`/correlation ID quando disponível.

Use mensagens de evento como `employee.event.consumed`, `employee.event.persisted` e `employee.event.failed`. Não registre payload completo, e-mail, tokens, credenciais ou dados pessoais sensíveis. Registre exceção em contexto interno apropriado sem vazar informação na resposta HTTP.

## Falhas e idempotência

- Consumidores devem ser idempotentes e seguros para entrega pelo menos uma vez.
- Trate duplicatas por `eventId`; uma duplicata já persistida deve concluir o processamento sem novo registro.
- Falhas transitórias devem usar retry limitado com backoff.
- Falhas permanentes ou payload inválido devem ir para DLQ após política configurada e gerar log/alerta adequado.
- Não descarte silenciosamente mensagens nem confirme offsets antes do processamento durável.

## Testes obrigatórios

- Testes unitários verificam publicação após criação e após transição ACTIVE -> INACTIVE, e ausência de publicação para falhas ou transição repetida.
- Testes unitários cobrem mapeamento e validação dos payloads.
- Testes do consumidor verificam logs/contexto de processamento quando viável e persistência do histórico.
- Testes cobrem duplicata de `eventId`, retry e tratamento de falha.
- Testes de integração usam Kafka de teste aprovado pelo projeto (por exemplo, Testcontainers quando disponível); não afirmem integração real se só mocks foram usados.
- Verifique que a gravação no histórico ocorre antes do ack do offset.
- Execute `mvn test` e reporte limitações do ambiente, especialmente ausência de broker ou Docker.

## Critérios de aceite

- `EmployeeCreatedEvent` é publicado após criação bem-sucedida.
- `EmployeeStatusChangedEvent` é publicado ao inativar, apenas para mudança real de status.
- Consumidores internos processam os dois eventos, geram logs customizados e atualizam `employee_events`.
- Kafka está isolado em adaptadores e o domínio/aplicação dependem de ports.
- Histórico e consumidores são idempotentes; erros têm retry/DLQ documentados.
- Estratégia de consistência banco/Kafka está implementada ou sua limitação está claramente declarada.
- Configurações e segredos não ficam hardcoded ou versionados.
