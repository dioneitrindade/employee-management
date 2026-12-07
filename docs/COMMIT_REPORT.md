# Relatório de commits e evidências

**Repositório:** [dioneitrindade/employee-management](https://github.com/dioneitrindade/employee-management)  
**Branch deste relatório:** [`feature/jira-1`](https://github.com/dioneitrindade/employee-management/tree/feature/jira-1)  
**Data da consolidação:** 2026-12-07

## Resumo executivo

A branch `feature/jira-1` foi integrada à `main` pelo PR [#20 — Feature/jira 1](https://github.com/dioneitrindade/employee-management/pull/20), marcado como merged em 2026-12-07 às 20:07:15 UTC. O commit de merge na `main` é [`cfcf1a6c28d7b7b2436d40ffcdaf2c28333a2c67`](https://github.com/dioneitrindade/employee-management/commit/cfcf1a6c28d7b7b2436d40ffcdaf2c28333a2c67).

O PR informa 36 commits e 103 arquivos alterados. Consulte a aba de commits do PR para a listagem integral e autoritativa: [PR #20 — Commits](https://github.com/dioneitrindade/employee-management/pull/20/commits).

## Evidências de commits relacionados à atividade nesta conversa

| SHA | Mensagem | Evidência |
|---|---|---|
| `99a88148a059bb9f8eb16f9e3f874862163e7930` | Document API examples in Postman format | [Commit](https://github.com/dioneitrindade/employee-management/commit/99a88148a059bb9f8eb16f9e3f874862163e7930) |
| `b468c29f7cfe3e782efbccae2ab505e199b69407` | Fix README Postman examples and implementation limitations | [Commit](https://github.com/dioneitrindade/employee-management/commit/b468c29f7cfe3e782efbccae2ab505e199b69407) |
| `4b2ca5e14c0cfa907d0bf86ca8cdd6dd6c167fb3` | Adjust Readme | [Commit](https://github.com/dioneitrindade/employee-management/commit/4b2ca5e14c0cfa907d0bf86ca8cdd6dd6c167fb3) |
| `187d0a78ca0c1f8c41649dd5e6bf555ceec2ae1d` | Implement employee listing and department search | [Commit](https://github.com/dioneitrindade/employee-management/commit/187d0a78ca0c1f8c41649dd5e6bf555ceec2ae1d) |
| `cfcf1a6c28d7b7b2436d40ffcdaf2c28333a2c67` | Feature/jira 1 (#20), merge para `main` | [Commit de merge](https://github.com/dioneitrindade/employee-management/commit/cfcf1a6c28d7b7b2436d40ffcdaf2c28333a2c67) |

Os commits do README foram feitos em linhas de trabalho distintas; esta tabela os relaciona como evidências da atividade, não afirma que todos são ancestrais da branch `feature/jira-1` ou parte do PR #20. O PR e o commit de merge são as fontes para confirmar o que efetivamente foi integrado à `main`.

## Funcionalidades relevantes verificadas no histórico

- O commit `187d0a7` implementa métodos de listagem e pesquisa por departamento no port de persistência, adaptador, repositório, serviço e testes.
- O PR #20 registra a integração da branch `feature/jira-1` na `main`.
- A operação `DELETE /employees/{id}` realiza desativação lógica (`ACTIVE` para `INACTIVE`), não remoção física.

## Testes e limites desta evidência

- Este relatório foi elaborado a partir dos metadados e links disponíveis no GitHub.
- Não foram executados testes Maven durante a elaboração deste documento; não se afirma que os testes passaram.
- Nenhuma alteração descartada durante a conversa é listada como commit.
- Para validar localmente o estado integrado, use `git checkout main`, atualize a branch e execute `mvn clean verify`.

## Referências

- [PR #20](https://github.com/dioneitrindade/employee-management/pull/20)
- [Commits do PR #20](https://github.com/dioneitrindade/employee-management/pull/20/commits)
- [Commit de merge na main](https://github.com/dioneitrindade/employee-management/commit/cfcf1a6c28d7b7b2436d40ffcdaf2c28333a2c67)
- [Branch `feature/jira-1`](https://github.com/dioneitrindade/employee-management/tree/feature/jira-1)
