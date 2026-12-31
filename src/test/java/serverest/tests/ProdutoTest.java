package serverest.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import serverest.client.CarrinhoClient;
import serverest.client.ProdutoClient;
import serverest.factory.ProdutoFactory;
import serverest.model.Carrinho;
import serverest.model.Produto;
import serverest.support.MassaDeTeste;
import serverest.support.MassaDeTeste.UsuarioLogado;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;

@Epic("ServeRest")
@Feature("Produtos")
class ProdutoTest {

    private final ProdutoClient produtos = new ProdutoClient();
    private final CarrinhoClient carrinhos = new CarrinhoClient();
    private final MassaDeTeste massa = new MassaDeTeste();

    @AfterEach
    void limparMassa() {
        massa.limpar();
    }

    @Test
    @DisplayName("Administrador deve cadastrar produto")
    void administradorDeveCadastrarProduto() {
        UsuarioLogado admin = massa.administrador();
        Produto produto = ProdutoFactory.comPrecoEEstoque(250, 8);

        Response resposta = produtos.cadastrar(produto, admin.token());
        String id = resposta.path("_id");
        massa.registrarProduto(id, admin); // antes de validar, para a limpeza sempre funcionar

        resposta.then()
                .statusCode(201)
                .body("message", equalTo("Cadastro realizado com sucesso"));

        produtos.buscarPorId(id)
                .then()
                .statusCode(200)
                .body("nome", equalTo(produto.nome()))
                .body("preco", equalTo(250))
                .body("quantidade", equalTo(8));
    }

    @Test
    @DisplayName("Não deve cadastrar produto sem token")
    void naoDeveCadastrarSemToken() {
        produtos.cadastrarSemToken(ProdutoFactory.comEstoque(1))
                .then()
                .statusCode(401)
                .body("message", equalTo(
                        "Token de acesso ausente, inválido, expirado ou usuário do token não existe mais"));
    }

    @Test
    @DisplayName("Usuário comum não deve cadastrar produto")
    void usuarioComumNaoDeveCadastrarProduto() {
        UsuarioLogado cliente = massa.usuarioComum();

        produtos.cadastrar(ProdutoFactory.comEstoque(1), cliente.token())
                .then()
                .statusCode(403)
                .body("message", equalTo("Rota exclusiva para administradores"));
    }

    @Test
    @DisplayName("Não deve cadastrar dois produtos com o mesmo nome")
    void naoDeveRepetirNome() {
        UsuarioLogado admin = massa.administrador();
        Produto existente = ProdutoFactory.comEstoque(1);
        massa.produto(existente, admin);
        Produto repetido = new Produto(existente.nome(), 999, "Outra descrição", 3);

        produtos.cadastrar(repetido, admin.token())
                .then()
                .statusCode(400)
                .body("message", equalTo("Já existe produto com esse nome"));
    }

    @Test
    @DisplayName("Deve recusar preço zero e quantidade negativa")
    void deveRecusarValoresInvalidos() {
        UsuarioLogado admin = massa.administrador();

        produtos.cadastrar(ProdutoFactory.comPrecoEEstoque(0, -1), admin.token())
                .then()
                .statusCode(400)
                .body("preco", equalTo("preco deve ser um número positivo"))
                .body("quantidade", equalTo("quantidade deve ser maior ou igual a 0"));
    }

    @Test
    @DisplayName("Não deve excluir um produto que está em um carrinho")
    void naoDeveExcluirProdutoEmCarrinho() {
        UsuarioLogado admin = massa.administrador();
        UsuarioLogado cliente = massa.usuarioComum();
        String idProduto = massa.produto(ProdutoFactory.comEstoque(5), admin);
        String idCarrinho = carrinhos.criar(Carrinho.com(idProduto, 1), cliente.token())
                .then().statusCode(201).extract().path("_id");

        produtos.excluir(idProduto, admin.token())
                .then()
                .statusCode(400)
                .body("message", equalTo("Não é permitido excluir produto que faz parte de carrinho"))
                .body("idCarrinhos", contains(idCarrinho));

        produtos.buscarPorId(idProduto).then().statusCode(200);
    }
}
