---
name: openapi-contract-evolution
description: Cria e evolui contratos Swagger/OpenAPI 3.0 para Employee Management, incluindo endpoints, modelos, status codes padronizados e compatibilidade com extensão futura.
---

# Skill: contrato e evolução OpenAPI 3.0

Use esta skill ao criar, atualizar ou revisar a especificação Swagger/OpenAPI do projeto.

## Arquivos principais

- Especificação: `src/main/resources/openapi/openapi.yaml`
- Contrato gerado ou publicado: `openapi.yaml` na raiz, se o projeto adotar publicação explícita
- Testes de contrato: `src/test/resources/contract`

Não mantenha modelos divergentes entre a especificação e as entidades Java. A especificação deve representar a API pública, não a implementação JPA.

## Requisitos da API

A API deve expor:

- `GET /employees`
- `POST /employees`
- `DELETE /employees/{id}`
- `GET /employees/search?department=RH`
- `POST /departments`
- `POST /positions`

Os modelos obrigatórios são:

- `Employee`: `id`, `name`, `email`, `departmentId`, `positionId`, `createdAt`, `status`
- `Department`: `id`, `name`, `costCenterCode`
- `Position`: `id`, `title`, `level` (`Junior`, `Pleno`, `Sênior`)

## Regras do contrato

1. Use `openapi: 3.0.3` ou versão OpenAPI 3.0 compatível.
2. Versione o contrato por meio de `info.version` e versionamento de caminho somente quando houver mudança incompatível.
3. Use `operationId` únicos e semânticos em cada operação.
4. Use `requestBody.required: true` para criação.
5. Separe payloads de entrada e saída quando o identificador ou campos gerados pelo servidor não forem enviados pelo cliente.
6. Não exponha entidades JPA ou detalhes de persistência.
7. Use componentes reutilizáveis para schemas, parâmetros, headers e respostas.
8. `departmentId` e `positionId` devem representar IDs UUID ou inteiros conforme o identificador efetivo das entidades Java. Não declare tipos diferentes entre domínio e contrato.
9. Use `format: date-time` e RFC 3339 para `createdAt`.
10. Use `email` com `format: email` e valide limitação máxima de tamanho.
11. Defina `status` como enum fechado quando os estados forem conhecidos. Use strings explícitas no contrato.
12. Defina `level` como enum com `Junior`, `Pleno`, `Sênior`.
13. Para pesquisa, preserve o parâmetro `department` como `?department=RH` e considere exigir pelo menos um filtro ou retornar todos no mínimo.

## Status codes padronizados

Gere respostas consistentes em todas as operações:

- `200`: operação síncrona concluída e recurso retornado ou lista retornada
- `201`: recurso criado; incluir `Location` e corpo do recurso quando disponível
- `204`: exclusão concluída sem corpo
- `400`: sintaxe inválida, parâmetros inválidos ou payload malformado
- `401`: autenticação ausente ou inválida
- `403`: usuário autenticado sem autorização
- `404`: recurso ou rota inexistente
- `409`: conflito, como e-mail duplicado ou código de centro de custo duplicado
- `422`: payload válido sintaticamente, mas não processável pelas regras de negócio
- `500`: falha interna não especificada
- `503`: serviço ou dependência temporariamente indisponível

Defina `ProblemDetails` conforme RFC 7807 para erros estruturados:

```yaml
components:
  schemas:
    ProblemDetails:
      type: object
      required: [type, title, status]
      properties:
        type:
          type: string
          format: uri-reference
        title:
          type: string
        status:
          type: integer
        detail:
          type: string
        instance:
          type: string
          format: uri-reference
        violations:
          type: array
          items:
            $ref: '#/components/schemas/Violation'
```

Reaproveite componentes de respostas como `BadRequest`, `Unauthorized`, `Forbidden`, `NotFound`, `Conflict`, `UnprocessableEntity`, `InternalServerError`, `ServiceUnavailable` e `ProblemDetails`.

## Respostas por operação

### GET /employees

- 200: lista de funcionários
- 400, 401, 403, 500, 503

### POST /employees

- 201: colaborador criado
- 400, 401, 403, 409, 422, 500, 503
- `Location: /employees/{id}`

### DELETE /employees/{id}

- 204: excluído
- 400, 401, 403, 404, 409, 500, 503

### GET /employees/search

- 200: colaboradores encontrados
- 400, 401, 403, 500, 503

### POST /departments

- 201: departamento criado
- 400, 401, 403, 409, 422, 500, 503
- `Location: /departments/{id}`

### POST /positions

- 201: cargo criado
- 400, 401, 403, 409, 422, 500, 503
- `Location: /positions/{id}`

## Paginação e filtros

Para endpoints de lista, adicione parâmetros opcionais e consistentes:

- `page`: inteiro, mínimo `0`, padrão `0`
- `size`: inteiro, mínimo `1`, máximo `100`, padrão `20`
- `sort`: string, por exemplo `name,asc`

Uma resposta paginada não é obrigatória nesta versão inicial, mas os campos não devem surgir isoladamente em uma operação. Use `EmployeeList` ou mantenha um array simples apenas se o requisito for explicitamente uma coleção simples.

## Evolução compatível

1. Adicionar campos opcionais, endpoints, valores de enum novos com cautela e parâmetros opcionais são mudanças compatíveis quando não alteram respostas existentes.
2. Não remover campos sem desativação e período de migração.
3. Não alterar tipos, renomear propriedades ou tornar campos opcionais obrigatórios sem nova major ou nova URL versionada.
4. Não mudar o significado de `status`, `level` ou códigos sem plano de migração.
5. Forneça cabeçalhos ou padrões de datação para deprecação quando aplicável:
   - `Deprecation: true`
   - `Sunset: <HTTP-date>`
   - documentação da substituição no campo `deprecated` ou em `description`
6. Para mudanças incompatíveis, crie a nova versão no caminho, por exemplo `/v2/employees`, ou publique uma nova specification major.
7. Manter `departmentId` e `positionId` como referências, em vez de objetos aninhados, preserva baixo acoplamento.

## Eventos assíncronos

Não misture a especificação REST com a infraestrutura de mensageria. Quando houver eventos internos:

- descreva o evento em um contrato separado, como AsyncAPI ou mensagem JSON documentada
- use envelope versionado (`eventId`, `eventType`, `occurredAt`, `data`, `schemaVersion`)
- para novo colaborador cadastrado, use `employee.created.v1`
- não exponha detalhes do broker na API REST
- mantenha o contrato de evento independente da entidade JPA

## Processo para alteração

1. Identifique se a alteração é compatível ou incompatível.
2. Atualize os schemas reutilizáveis em `components`.
3. Atualize somente os endpoints diretamente afetados.
4. Atualize exemplos, descrições e status codes.
5. Execute validação OpenAPI 3.0.
6. Gere ou revise testes de contrato.
7. Compare o diff da especificação antes do merge.

## Critérios de aceite

- O contrato é OpenAPI 3.0 válido.
- Todos os endpoints solicitados estão presentes.
- Os três modelos obrigatórios estão definidos.
- Os status codes padronizados estão registrados.
- Os erros possuem modelo RFC 7807 reutilizável.
- O contrato não vazou entidades JPA ou detalhes de infraestrutura.
- Alterações futuras seguem regras explícitas de compatibilidade.
