# Cenários de teste

As mensagens e os status abaixo foram observados na ServeRest 3.8.0.

## Login (`POST /login`)

- [x] Login com dados válidos: 200 e token no campo `authorization`
- [x] Senha incorreta: 401, "Email e/ou senha inválidos"
- [x] Email não cadastrado: 401, com a mesma mensagem da senha incorreta
- [x] Email e senha ausentes: 400, uma mensagem por campo
- [x] Email em formato inválido: 400

## Usuários (`/usuarios`)

- [x] Cadastrar e consultar pelo id: 201 e depois 200, com contrato validado
- [x] Email já cadastrado: 400, "Este email já está sendo usado"
- [x] Campos obrigatórios ausentes: 400, uma mensagem por campo
- [x] Consultar id inexistente: 400, "Usuário não encontrado"
- [x] Alterar usuário existente: 200, e a consulta mostra o novo valor
- [x] Excluir usuário com carrinho: 400

## Produtos (`/produtos`)

- [x] Administrador cadastra produto: 201
- [x] Sem token: 401
- [x] Usuário comum: 403, "Rota exclusiva para administradores"
- [x] Nome repetido: 400, "Já existe produto com esse nome"
- [x] Preço zero e quantidade negativa: 400, uma mensagem por campo
- [x] Excluir produto que está em um carrinho: 400

## Carrinhos (`/carrinhos`)

- [x] Criar carrinho: 201, com preço total e quantidade total corretos
- [x] Criar carrinho reduz o estoque do produto
- [x] Quantidade maior que o estoque: 400
- [x] Segundo carrinho para o mesmo usuário: 400
- [x] Cancelar a compra devolve o estoque
- [x] Concluir a compra mantém a baixa no estoque

## Fluxo completo

- [x] Cadastrar usuário, fazer login, criar carrinho, concluir a compra e conferir o estoque
