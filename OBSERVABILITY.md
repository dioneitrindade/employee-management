# Observabilidade

## Logs

A aplicação grava logs estruturados JSON no console usando o formato Logstash do Spring Boot. O filtro HTTP em `HttpRequestObservabilityFilter` registra início e conclusão de cada requisição com método, caminho sem query string, status, duração e `X-Correlation-ID`. IDs recebidos são limitados a 64 caracteres seguros; valores inválidos são substituídos por UUID e o ID resultante é devolvido na resposta.

Os corpos e headers de request/response não são registrados para evitar exposição de dados pessoais, tokens e credenciais. Para correlacionar chamadas, use `X-Correlation-ID`; os trace/span IDs do Micrometer também são propagados ao MDC quando houver contexto de tracing.

O publisher Kafka registra publicação confirmada ou falha. O consumer já registra eventos consumidos, duplicados e falhas com `eventType`, `eventId`, `employeeId` e duração. Os payloads não devem ser incluídos nos logs. O tratamento de falha de consumo tem retry e DLT conforme `EmployeeKafkaErrorHandlingConfiguration`.

## Métricas e traces

- Métricas Prometheus: `GET /actuator/prometheus`.
- Métricas Actuator: `GET /actuator/metrics`.
- Saúde: `/actuator/health`, `/actuator/health/liveness` e `/actuator/health/readiness`.
- Tracing usa Micrometer Tracing com bridge OpenTelemetry e exportação OTLP.
- `TRACING_SAMPLING_PROBABILITY` configura amostragem (padrão `0.1`).
- `OTEL_EXPORTER_OTLP_TRACES_ENDPOINT` configura o endpoint de traces (padrão local `http://localhost:4318/v1/traces`).
- `OTEL_EXPORTER_OTLP_TIMEOUT` configura o timeout do exportador.
- Spring Kafka observations estão habilitadas para producer e listener.

A dependência e configuração OTLP não iniciam um collector/backend. Para receber traces, execute e configure um collector compatível com OTLP. Configure também Prometheus para fazer scrape do endpoint protegido conforme a infraestrutura.

## Segurança e operação

O workflow/ambiente deve restringir acesso a endpoints de métricas e Actuator no ingress/rede. Não exponha endpoints administrativos publicamente. Não adicione tags métricas com IDs de funcionário, evento ou request: isso causa alta cardinalidade. Segredos, corpos, e-mails, tokens e credenciais nunca devem ser registrados.

## Validação local

```bash
mvn test
mvn clean verify
```

O teste `HttpRequestObservabilityFilterTest` valida resposta HTTP e geração/propagação segura do correlation ID. Testes com Kafka real e exportação OTLP dependem de broker e collector disponíveis, respectivamente.
