# Testes de API: ServeRest

[![Testes de API](https://github.com/CamillaLacerda/serverest-api-tests/actions/workflows/testes.yml/badge.svg)](https://github.com/CamillaLacerda/serverest-api-tests/actions/workflows/testes.yml)

Testes automatizados da [ServeRest](https://serverest.dev), uma API REST de loja virtual criada para a prática de testes. O projeto está em construção: a [lista de cenários](docs/cenarios.md) mostra o que já está pronto e o que falta.

**[Ver o último relatório Allure](https://camillalacerda.github.io/serverest-api-tests/)**

## Tecnologias

Java 21, Maven, JUnit, RestAssured, JSON Schema, Allure Report e GitHub Actions.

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
| `config` | Configuração comum das requisições |
| `client` | Como chamar cada rota da API, sem validações |
| `model` | Dados enviados para a API |
| `factory` | Massa de dados única para cada teste |
| `tests` | Cenários e validações |
| `resources/schemas` | Contratos das respostas (JSON Schema) |

## Decisões

- **Testes independentes:** cada teste cria a própria massa e apaga o que criou, então a ordem de execução não importa.
- **API dentro do pipeline:** o GitHub Actions inicia uma ServeRest própria, com versão fixa. Assim, uma falha indica um problema no teste ou na API, e não dados alterados por outra pessoa.
- **Validação além do status:** o teste de cadastro também consulta o usuário criado e confere o contrato da resposta.

## Uso de IA

A estrutura inicial e o teste de exemplo foram criados com apoio de IA (Claude).
