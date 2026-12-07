---
name: observability
description: Implementa e valida logs estruturados, correlação HTTP/Kafka, métricas e tracing distribuído no Employee Management.
---

# Skill: observabilidade

Use esta skill ao criar, revisar ou executar observabilidade no Employee Management, projeto Java 17, Spring Boot 3.4.x, Spring Kafka e arquitetura hexagonal.

## Objetivos obrigatórios

1. Produzir logs estruturados em JSON para requisições e respostas HTTP.
2. Sinalizar publicação, sucesso, falha e consumo de mensagens Kafka em logs com campos pesquisáveis.
3. Disponibilizar métricas e tracing exportável, além de endpoints Actuator seguros.
4. Correlacionar logs e spans sem vazar payloads, PII ou credenciais.
5. Documentar como executar localmente, configurar o collector e validar os sinais.

## Procedimento

1. Inspecione `pom.xml`, configuração Spring, filtros/controllers, produtores, consumidores, error handlers, Actuator e workflows.
2. Reutilize métricas e logs existentes; não duplique instrumentação nem adicione endpoints de debug expostos.
3. Configure logs JSON por meio dos recursos da versão do Spring Boot em uso.
4. Registre uma entrada e uma conclusão por request HTTP, contendo método, rota sem query string, status, duração e correlation ID. O correlation ID recebido deve ser validado/limitado ou gerado localmente e devolvido em header.
5. Nunca grave corpos de request/response, headers de autenticação, cookies, tokens, senhas ou dados pessoais. Se o requisito exigir body logging, pare e proponha allowlist explícita, mascaramento e retenção antes de implementar.
6. Para Kafka, registre operação, tópico, event type, event ID, chave quando segura, resultado, duração e metadados de entrega disponíveis. Registre falhas e rethrows sem serializar payload.
7. Ative observações do producer e listener Kafka; não alegue entrega exactly-once nem sucesso do broker sem confirmação do send.
8. Instrumente métricas com nomes de baixa cardinalidade. Nunca use employeeId, eventId, request ID, email ou mensagem como tags.
9. Configure tracing via Micrometer/OTel e exportação OTLP por endpoint configurável. Use sampling configurável e desativável; não fixe endpoints secretos.
10. Restrinja endpoints Actuator; exponha somente os necessários e nunca `env`, `configprops`, `heapdump` ou dados sensíveis publicamente.
11. Crie ou atualize testes para filtros, headers, status e correlação; mantenha teste sem broker para comportamento local e use teste de integração com broker quando disponível.
12. Atualize `OBSERVABILITY.md`, verifique `mvn clean verify` se a execução local estiver disponível e informe limites de ambiente.

## Campos recomendados

### HTTP

- `event`: `http.request.started` ou `http.request.completed`
- `correlationId`, `traceId`, `spanId`
- `http.method`, `http.route` (template de rota, se disponível; nunca query string)
- `http.status_code`, `duration_ms`, `outcome`

### Kafka

- `event`: `kafka.message.publish.started`, `kafka.message.published`, `kafka.message.publish.failed`, `kafka.message.consumed` ou `kafka.message.consume.failed`
- `messaging.system`, `messaging.destination.name`, `messaging.operation`
- `event.type`, `event.id`, `messaging.kafka.partition`, `messaging.kafka.offset`
- `duration_ms`, `outcome`

## Telemetria

- Métricas: Micrometer e endpoint Prometheus com contador, duração, falhas e métricas Kafka de baixa cardinalidade.
- Traces: Micrometer Tracing com bridge OpenTelemetry e exporter OTLP configurável.
- Logs: JSON em console, com trace/span/correlation IDs quando presentes.
- O collector/backend OTLP é infraestrutura externa; dependência e configuração não significam que um collector esteja rodando.

## Segurança e privacidade

- Não registre payload de empregado nem corpo de request/response.
- Não use IDs de entidade como tags métricas.
- Não inclua exceções com conteúdo sensível; sanitize mensagens quando necessário.
- Defina retenção, acesso e alertas no backend de observabilidade, fora do código.

## Critérios de aceite

- Requisições têm log estruturado de início e conclusão, correlation ID e status/duração.
- Produtor sinaliza início, confirmação/falha e destino; consumer sinaliza consumo/falha.
- Tracing e métricas possuem dependências e configuração verificáveis.
- Há teste de correlação HTTP e logs não expõem corpos ou segredos.
- Documentação distingue implementação local de infraestrutura externa ainda não configurada.
- Build/teste não é declarado como executado sem resultado real.
