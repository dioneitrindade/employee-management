# Diário de engenharia com agentes

## 1. Setup

- **Ferramentas:** GitHub Copilot em github.com, com ferramentas de GitHub REST, escrita de arquivos, criação de branches e busca no repositório.
- **Modelo:** não houve identificação explícita do modelo; este diário registra o agente como GitHub Copilot/@copilot, sem atribuir um modelo não informado.
- **Repositório:** `dioneitrindade/employee-management`.
- **Branches usadas:** `feature/jira-1`, `feature/architecture-documentation-skill` e `feature/skills-governance-kit`.
- **Contexto fornecido:** arquivos do repositório, skills existentes, arquivos Java, Maven, OpenAPI, arquitetura, CI e commits/PRs relevantes.
- **Automação configurada:** CI Maven existente em `.github/workflows/ci.yml`; foi proposta uma salvaguarda adicional em `scripts/check-ai-safeguards.sh`, sem indicar que ela já estava executada sem evidência.
- **Integrações:** GitHub para branches, arquivos e PRs; Maven para build/teste; Prometheus/OTLP foram definidos no projeto, mas a execução de collector e broker não foi presumida.
- **Política de trabalho:** mudanças por branch; confirmação antes de escrita; não registrar dados sensíveis; separar implementação de evidência e não declarar testes sem execução.

## 2. Divisão do trabalho

| Parte | Responsável | Por quê |
|---|---|---|
| Investigação inicial do repositório e inventário de skills | Copilot | O agente tinha acesso direto aos arquivos e podia comparar padrões existentes |
| Definição da arquitetura hexagonal e decisões duradouras | Eu + Copilot | Eu defini requisitos e aprovava direção; o agente consolidou padrões em ADRs |
| Diagramas de arquitetura e sequência | Copilot, com confirmação minha | Trabalho documental repetitivo, baseado no código já identificado |
| Implementação da observabilidade | Copilot, com revisão minha | O agente criou skill, dependências, configuração, filtros e logs; eu confirmei as alterações |
| Testes unitários de observabilidade | Copilot | Geração mecânica de testes a partir das classes existentes |
| Correção dos testes Kafka | Eu detectei o compilador; Copilot corrigiu | O erro exigia adaptar tipos e APIs da versão usada |
| Criação da branch base | Copilot, com confirmação minha | Operação Git direto e reversível |
| PRD, SPEC, ADRs e diário | Eu + Copilot | Eu determinei o conteúdo exigido; o agente estruturou e relacionou os artefatos |
| Arquitetura e design de banco/Kafka | Eu + Copilot | Regras funcionais eram minhas ou já documentadas; o agente verificou consistência arquitetural |
| Decisões finais de permissões e salvaguardas | Eu | Autorização, segurança e risco são decisões humanas |

### Início antes das skills

Antes da criação das skills, o projeto já possuía instruções pontuais em arquivos como `create-endpoints-openapi`, `create-entities` e `unit-testing`. O trabalho começou com leitura do código e confirmação humana antes das escritas.

As skills `observability` e `skills-governance-kit` surgiram em resposta a tarefas repetidas: observabilidade apareceu ao pedir logs, Kafka e telemetria; governança apareceu ao solicitar PRD, SPEC, ADRs, sessões, dados proibidos, permissões e salvaguardas.

## 3. Decisões

| # | Decisão | O que o agente sugeriu | O que eu decidi | Por quê | Referência |
|---|---|---|---|---|---|
| 1 | Usar confirmação antes de escrita no GitHub | Aplicar diretamente após entendimento | Exigir confirmação explícita | Evita alteração inesperada em branches e evita commits indevidos | Conversa e commits posteriores |
| 2 | Manter branch separada da observabilidade | Trabalhar em `feature/jira-1` | Confirmar `feature/architecture-documentation-skill` | Isola a alteração documental/telemetria da linha principal | PR #14–#16 |
| 3 | Usar OpenTelemetry e Prometheus | Adicionar Micrometer Prometheus, bridge OTel e exporter OTLP | Aprovar a implementação proposta | Cobrir métricas e tracing sem substituir a configuração HTTP/Kafka | `.github/skills/observability/SKILL.md` |
| 4 | Não registrar payloads ou PII | Logs de metadados apenas | Aprovar essa regra | Payloads e identificadores pessoais aumentam risco de vazamento | ADR observabilidade |
| 5 | Usar outbox com Kafka | Evitar dual-write ingênuo e registrar evento pendente | Manter a arquitetura do outbox já adotada | Preserva consistência local e permite retry | ADR 0002 |
| 6 | Testar com mocks antes de broker real | Usar mocks unitários e declarar Testcontainers futuramente | Não alegar integração real sem broker | Mocks verificam fluxo, não end-to-end nem infraestrutura | Skill de Kafka e testes |
| 7 | Criar base governance a partir de `feature/jira-1` | Criar a branch solicitada | Confirmar o base correto | Preserva a linha funcional existente sem carregar trabalho paralelo | Branch `feature/skills-governance-kit` |
| 8 | Separar documentação em PRD/SPEC/ADRs | Consolidar tudo em um único README | Manter documentos por objetivo | PRD trata necessidade, SPEC trata kit e ADR registra decisões duráveis | `docs/prd.md`, `docs/spec.md`, `docs/adr/` |

## 4. Intervenções (mínimo 5)

### Intervenção 1 — Erro de compilação por `serializedKeySize()` e `serializedValueSize()`

- **O que o agente fez:** criou um teste que tentou obter tamanhos serializados chamando métodos inexistentes em `ProducerRecord`.
- **Como foi detectado:** Maven compilou e apontou os dois métodos não encontrados em `EmployeeEventOutboxPublisherTest`.
- **Como corrigi:** substituí a criação de metadados por tamanhos conhecidos de chave e payload.
- **O que mudei para não repetir:** reforçar no skill de testes a regra de usar APIs disponíveis e evitar construir objetos Kafka sem API compatível; validar o teste com compilador.

### Intervenção 2 — Conversão lossante entre `long` e `int`

- **O que o agente fez:** passou `offset` do tipo `long` ao construtor de `RecordMetadata` que exige um índice `int`.
- **Como foi detectado:** javac informou “incompatible types: possible lossy conversion from long to int”.
- **Como corrigi:** usei `Math.toIntExact(offset)` no teste.
- **O que mudei para não repetir:** exigir compilação completa e atenção a assinaturas Kafka por versão da dependência.

### Intervenção 3 — Confusão sobre criação da imagem

- **O que o agente fez:** em mensagens sucessivas afirmava ou aguardava criação sem diferenciar claramente fonte PlantUML e SVG.
- **Como foi detectado:** a sequência mostrou `employee-sequence.puml` criado antes de `employee-sequence.svg`.
- **Como corrigi:** gerei os dois artefatos separadamente, com confirmação.
- **O que mudei para não repetir:** pedidos que produzem artefatos derivados devem declarar o formato de saída e confirmar o arquivo específico.

### Intervenção 4 — Confirmações pendentes e escrita antecipada

- **O que o agente fez:** apresentou ações aguardando confirmação em vez de executar até receber aprovação.
- **Como foi detectado:** repetidamente a resposta indicava “Awaiting user confirmation. The tool has not run yet”.
- **Como corrigi:** mantive confirmações explícitas para criação de branch e arquivos.
- **O que mudei para não repetir:** toda operação de escrita deve informar a operação exata e aguardar confirmação quando a tarefa não autoriza diretamente.

### Intervenção 5 — Falta de permissão ao gravar no GitHub

- **O que o agente fez:** tentou enviar vários arquivos por `push_files` e recebeu “You don't have permission to push”.
- **Como foi detectado:** o GitHub respondeu com erro de autorização.
- **Como corrigi:** interrompi a escrita e não declarei os arquivos como criados.
- **O que mudei para não repetir:** antes de um lote, verificar status da autenticação; informar explicitamente que nada foi alterado quando a API rejeita a operação.

### Intervenção 6 — Possível declaração de build sem execução

- **O que o agente fez:** em um momento foi solicitado executar e validar, mas o comando Maven não havia sido executado por esta sessão.
- **Como foi detectado:** a resposta distinguia resultados obtidos localmente de operações que ainda aguardavam execução.
- **Como corrigi:** registrei apenas evidências verificadas e indiquei que a compilação/teste local ainda precisava ser executado pelo usuário ou ambiente.
- **O que mudei para não repetir:** usar linguagem temporal precisa: “foi criado”, “foi compilado” ou “ainda não foi executado”.

## 5. Evolução das skills

- **`create-entities`:** permaneceu focada em domínio separado de JPA e ports. Evoluiu menos por haver regras já claras; a validação continua exigindo `mvn test` sem afirmar sucesso não medido.
- **`database-config`:** manteve o recorte somente para H2. Isso evitou uma skill falsa de “banco agnóstico” sem testes por dialeto.
- **`liquibase-migration`:** existe na base para versionar mudanças de schema e não usar `ddl-auto` em persistentes.
- **`create-endpoints-openapi`:** passou a exigir atualização do contrato junto com a implementação e proibir vazamento de entidades JPA.
- **`openapi-contract-evolution`:** separa compatibilidade futura de criação simples de endpoint, evitando que uma mudança de contrato seja tratada como adição comum.
- **`kafka-domain-events`:** ganhou Transactional Outbox, idempotência por `eventId`, retry/DLT e separação de payloads sensíveis.
- **`observability`:** nasceu para cobrir logs HTTP/Kafka, mas evoluiu para incluir Prometheus, Micrometer/OTel, correlation ID, cardinalidade baixa e privacidade.
- **`unit-testing`:** consolidou testes unitários, integração, JaCoCo 80%, testes de Kafka e limitação explícita sobre Docker/broker.
- **`docker-readiness`:** permaneceu separada de CI para não confundir empacotamento local com pipeline.
- **`github-actions-ci`:** permaneceu operacional e focada em build Java 17/Maven em PR e push.

## 6. Prompts e skills

### Prompt que funcionou 1 — implementação de observabilidade

```text
Preciso que seja criado uma skill de observabilidade com os seguintes requisitos.

Logs esturutados de request e response e das mensagerias com o kafka sinalizando o envio e consumo de mensagens, preciso que tenha telemetria nesse projeto tambem. Crie a skill e execute
```

Funciona porque combina escopo funcional, requisitos arquiteturais, destino da implementação e exigência de execução; apesar do erro ortográfico, ficou claro que o pedido era observabilidade com Kafka e telemetria.

### Prompt que funcionou 2 — correção da compilação

```text
Possui erros

incompatible types: possible lossy conversion from long to int

[INFO] COMPILATION ERROR
```

Funciona porque fornece o diagnóstico do compilador, o arquivo e a linha; permite correção focada sem alterar requisitos não relacionados.

### Prompt que falhou — confirmação implícita

Primeira versão:

```text
Crie a skill e execute
```

O recorte estava claro, mas a falta de definição explícita de branch, base e confirmação permitiu ambiguidade sobre onde alterar o repositório.

Reescrita recomendada:

```text
Crie a skill no diretório .github/skills/observability/SKILL.md na branch feature/jira-1
ou em uma nova branch criada a partir dela. Antes de criar ou alterar arquivos no GitHub,
confirme a branch e o conjunto exato de arquivos.
```

## 7. Verificação

A correção não depende apenas dos testes escritos pelo agente:

- revisar o diff completo e procurar mudanças fora do escopo;
- executar `mvn clean test` e `mvn clean verify` no ambiente local;
- revisar o relatório JaCoCo em `target/site/jacoco/index.html`;
- comparar contratos OpenAPI com controllers e DTOs;
- validar que domínio não importa Spring, JPA, Kafka ou HTTP;
- confirmar que nenhum segredo aparece em arquivos, logs ou payloads;
- exigir broker real para afirmar consumo, retry e DLT end-to-end;
- exigir collector real para afirmar exportação OTLP;
- usar revisão humana em PR e CI antes de merge;
- não tratar compilação de teste como resultado funcional de integração com Kafka.

No estado documentado, a execução local completa não pôde ser confirmada nesta sessão. Portanto, o diário não afirma que todos os testes passaram.

## 8. O que eu não deleguei

- Aprovação de arquitetura e escolha de padrões duradouros.
- Decisão de quais dados são sensíveis e quais podem entrar no contexto.
- Autorização de escrita no GitHub.
- Acesso a secret, banco produtivo, Kafka produtivo ou collector.
- Publicação final de branch ou merge em branch protegida.
- Declaração de cobertura, integração real ou sucesso de build sem resultado executado.
- Revisão final de segurança, compliance e impacto operacional.

## 9. Números

- **Tempo total aproximado:** não medido automaticamente; estimativa não disponível pela sessão atual.
- **Percentual de código escrito por agente:** não medido por git attribution; estimativa possível apenas por diff, mas não registrada com precisão.
- **Custo:** não informado pela interface usada; sem estimativa confiável de tokens ou US$.

## 10. O que eu faria diferente

- Medir tempo, tokens e custo desde o início.
- Exportar o resumo da sessão em cada marco relevante, sem dados sensíveis.
- Definir antes a branch e o conjunto exato de arquivos para cada lote.
- Executar Maven imediatamente após cada criação de teste, em vez de esperar vários passos.
- Separar testes unitários da validação de infraestrutura Kafka e manter evidência distinta.
- Adicionar um script de salvaguardas ao CI antes de gerar muitos artefatos.
- Revisar permissões do agente e da integração GitHub antes de iniciar a operação de escrita.
- Evitar afirmar cobertura ou integração apenas pela presença de dependências e configuração.
