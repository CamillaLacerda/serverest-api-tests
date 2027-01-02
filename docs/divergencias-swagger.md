# Divergências entre a API e o Swagger

Os testes comparam cada resposta com o Swagger que a ServeRest publica em `/swagger.json`. Na versão 3.8.0, quatro respostas de erro trazem campos que a documentação não descreve.

| Código | Rota | Quando acontece | Swagger descreve | API devolve |
|---|---|---|---|---|
| DIV-01 | `DELETE /produtos/{_id}` | Produto está em um carrinho (400) | `message` e `idCarrinho` | `message` e `idCarrinhos` |
| DIV-02 | `POST /usuarios` | Campos ausentes (400) | `message` | Um campo por erro, como `nome` e `email` |
| DIV-03 | `POST /produtos` | Valores inválidos (400) | `message` | Um campo por erro, como `preco` e `quantidade` |
| DIV-04 | `POST /carrinhos` | Quantidade maior que o estoque (400) | `message` | `message` e `item` |

## Impacto

A DIV-01 é a mais importante: quem seguir a documentação vai ler `idCarrinho`, um campo que não existe na resposta. Nas outras, falta documentar campos que a API já devolve.

## Como os testes tratam

As quatro estão registradas em `ContratoSwagger.java`, cada uma limitada à sua rota, ao status 400 e aos seus campos. Qualquer outra diferença faz o teste falhar.

Quando a documentação for corrigida, a regra correspondente pode ser removida.
