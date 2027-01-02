# Testes de API: ServeRest

[![Testes de API](https://github.com/CamillaLacerda/serverest-api-tests/actions/workflows/testes.yml/badge.svg)](https://github.com/CamillaLacerda/serverest-api-tests/actions/workflows/testes.yml)

Testes automatizados da [ServeRest](https://serverest.dev), uma API REST de loja virtual criada para a prática de testes. São 24 cenários de login, usuários, produtos, carrinhos e fluxo de compra, descritos na [lista de cenários](docs/cenarios.md).

## Resultados

| Grupo | Cenários | Passaram |
|---|---|---|
| Login | 5 | 5 |
| Usuários | 6 | 6 |
| Produtos | 6 | 6 |
| Carrinhos | 6 | 6 |
| Fluxo de compra | 1 | 1 |
| **Total** | **24** | **24** |

Resultado da [execução na `main` em 31/12/2026](https://github.com/CamillaLacerda/serverest-api-tests/actions/runs/52992322057). O relatório é publicado de novo a cada mudança na `main`: **[ver o relatório mais recente](https://camillalacerda.github.io/serverest-api-tests/)**.

![Resumo do relatório Allure: 24 testes executados e 24 aprovados](docs/imagens/relatorio-resumo.png)

Cada teste mostra os passos executados, com a requisição e a resposta de cada um em anexo:

![Passos do teste de fluxo de compra no relatório Allure, todos aprovados](docs/imagens/relatorio-fluxo-de-compra.png)

## Tecnologias

Java 21, Maven, JUnit, RestAssured, Swagger (OpenAPI), JSON Schema, Allure Report e GitHub Actions.

## Como rodar

Você precisa do Java 21 ou superior e do Node.js, que é usado só para subir a API. O Maven não precisa estar instalado.

1. Em um terminal, inicie a API em `http://localhost:3000`:

   ```
   npx serverest@3.8.0 --nodoc
   ```

2. Em outro terminal, na pasta do projeto, rode os testes:

   ```
   sh mvnw test
   ```

3. Abra o relatório:

   ```
   sh mvnw allure:serve
   ```

No Windows, use `.\mvnw.cmd` no lugar de `sh mvnw`.

Para usar outro endereço, informe `"-Dbase.url=https://serverest.dev"`. O servidor público é compartilhado, então prefira a API local.

## Organização

| Pasta | Responsabilidade |
|---|---|
| `config` | Configuração comum das requisições e validação pelo Swagger |
| `client` | Como chamar cada rota da API, sem validações |
| `model` | Dados enviados para a API |
| `factory` | Massa de dados única para cada teste |
| `support` | Preparação e limpeza da massa usada pelos testes |
| `tests` | Cenários e validações |
| `resources/schemas` | Contratos das respostas (JSON Schema) |

## Decisões

- **Testes independentes:** cada teste cria a própria massa e apaga o que criou, então a ordem de execução não importa.
- **API dentro do pipeline:** o GitHub Actions inicia uma ServeRest própria, com versão fixa. Assim, uma falha indica um problema no teste ou na API, e não dados alterados por outra pessoa.
- **Contrato pelo Swagger:** toda resposta é comparada com o Swagger que a própria API publica. Rota, status ou campo fora da documentação faz o teste falhar. Isso revelou [quatro divergências](docs/divergencias-swagger.md) entre a API e a documentação.
- **Validação além do status:** o teste de cadastro também consulta o usuário criado e confere o contrato da resposta.
