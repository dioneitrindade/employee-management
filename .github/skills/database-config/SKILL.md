---
name: database-config
description: Orienta a criação e manutenção da configuração do banco H2 neste projeto, respeitando a arquitetura hexagonal e os princípios SOLID, sem implementar configuração de outros bancos.
---

# Skill: configuração do banco H2

Use esta skill quando a tarefa solicitar criar, revisar ou alterar a configuração de banco de dados do Employee Management.

## Escopo

- A configuração concreta criada por esta skill deve ser **somente para H2**.
- Esta skill fornece instruções para que a configuração H2 seja criada quando solicitada; não altere automaticamente arquivos de configuração ou dependências do projeto apenas por ler esta skill.
- Não crie profiles, drivers, dependências, URLs, exemplos executáveis ou propriedades para PostgreSQL, Oracle ou qualquer outro banco.
- Uma possível troca futura é apenas uma consideração arquitetural; requer solicitação e implementação separadas.

## Padrões arquiteturais

1. Mantenha domínio e casos de uso independentes do H2, JDBC, JPA e Spring Data.
2. Casos de uso devem depender de interfaces/ports em `application/port/out`, nunca de classes concretas do H2 ou do repositório Spring Data.
3. Mantenha as interfaces Spring Data, entidades JPA e mapeamentos em `adapter/out/persistence`.
4. A configuração de datasource é detalhe de infraestrutura: mantenha-a em `src/main/resources/application.properties` ou na configuração Spring já adotada pelo projeto; não a coloque em domínio, serviços ou controllers.
5. Não adicione lógica de conexão ao domínio nem injete `DataSource` em casos de uso.
6. Use injeção por construtor e dependências explícitas; evite estado global e service locator.
7. O adaptador de persistência implementa ports e isola detalhes tecnológicos, seguindo DIP e SRP.
8. Faça mudanças mínimas e coesas. Não altere contratos HTTP ou regras de negócio ao configurar H2.

## Configuração H2

Ao receber pedido explícito para criar ou atualizar a configuração, configure apenas H2 usando as propriedades suportadas pelo Spring Boot. Exemplo para ambiente local e desenvolvimento:

```properties
spring.datasource.url=${DB_URL:jdbc:h2:mem:employee_management;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE}
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=${DB_USERNAME:sa}
spring.datasource.password=${DB_PASSWORD:}
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.open-in-view=false
spring.h2.console.enabled=${H2_CONSOLE_ENABLED:true}
spring.h2.console.path=/h2-console
```

Diretrizes:

- Use banco H2 em memória como padrão para desenvolvimento/testes, se isso estiver alinhado à configuração atual do projeto.
- Externalize URL e credenciais H2 por variáveis de ambiente quando necessário. Não versione segredos.
- Habilite o console H2 somente em ambiente local; desabilite-o em ambientes compartilhados ou produtivos (`H2_CONSOLE_ENABLED=false`).
- Configure a estratégia de schema conforme o ambiente e as migrações adotadas. `create-drop` pode ser apropriado para testes efêmeros; não use `create-drop` para dados que precisem persistir.
- Não use `ddl-auto=update` como substituto de migrações controladas em ambientes persistentes.
- Não adicione configuração de outro banco como fallback.

## Evolução futura

A arquitetura hexagonal e os ports de persistência ajudam a reduzir o acoplamento, mas não garantem compatibilidade automática com qualquer banco. Se uma estratégia de banco mudar, aguarde solicitação específica e avalie separadamente drivers, profiles, dialects, tipos, esquema, migrações e testes. Não implemente essas alternativas dentro desta skill H2.

## Testes e validação

- Mantenha testes unitários de domínio e casos de uso independentes de banco, usando doubles/fakes dos ports.
- Use H2 nos testes de integração de persistência previstos pelo projeto.
- Verifique inicialização do contexto e conectividade H2 após alterar propriedades.
- Execute `mvn test` quando o ambiente permitir e reporte qualquer falha ou limitação; não afirme que os testes passaram sem executá-los.

## Critérios de aceite

- A skill instrui configuração somente do H2.
- Nenhuma configuração concreta de PostgreSQL, Oracle ou outros bancos é adicionada.
- O H2 permanece isolado na infraestrutura e nos adaptadores de persistência.
- Domínio e casos de uso não dependem da tecnologia de banco.
- A configuração segue SRP e DIP e não modifica a arquitetura hexagonal.
- Credenciais não são gravadas no repositório.
