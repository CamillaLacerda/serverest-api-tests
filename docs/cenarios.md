# Cenários de teste

As mensagens e os status abaixo foram observados na ServeRest 3.8.0.

## Login (`POST /login`)

- [ ] Login com dados válidos: 200 e token no campo `authorization`
- [ ] Senha incorreta: 401, "Email e/ou senha inválidos"
- [ ] Email não cadastrado: 401, com a mesma mensagem da senha incorreta
- [ ] Email e senha ausentes: 400, uma mensagem por campo
- [ ] Email em formato inválido: 400

## Usuários (`/usuarios`)

- [x] Cadastrar e consultar pelo id: 201 e depois 200, com contrato validado
- [ ] Email já cadastrado: 400, "Este email já está sendo usado"
- [ ] Campos obrigatórios ausentes: 400, uma mensagem por campo
- [ ] Consultar id inexistente: 400, "Usuário não encontrado"
- [ ] Alterar usuário existente: 200, e a consulta mostra o novo valor
- [ ] Excluir usuário com carrinho: 400

## Produtos (`/produtos`)

- [ ] Administrador cadastra produto: 201
- [ ] Sem token: 401
- [ ] Usuário comum: 403, "Rota exclusiva para administradores"
- [ ] Nome repetido: 400, "Já existe produto com esse nome"
- [ ] Preço zero e quantidade negativa: 400, uma mensagem por campo
- [ ] Excluir produto que está em um carrinho: 400

## Carrinhos (`/carrinhos`)

- [ ] Criar carrinho: 201, com preço total e quantidade total corretos
- [ ] Criar carrinho reduz o estoque do produto
- [ ] Quantidade maior que o estoque: 400
- [ ] Segundo carrinho para o mesmo usuário: 400
- [ ] Cancelar a compra devolve o estoque
- [ ] Concluir a compra mantém a baixa no estoque

## Fluxo completo

- [ ] Cadastrar usuário, fazer login, criar carrinho, concluir a compra e conferir o estoque
