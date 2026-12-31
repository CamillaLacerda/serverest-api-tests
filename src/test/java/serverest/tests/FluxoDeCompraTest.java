package serverest.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import serverest.client.CarrinhoClient;
import serverest.client.LoginClient;
import serverest.client.ProdutoClient;
import serverest.client.UsuarioClient;
import serverest.factory.ProdutoFactory;
import serverest.factory.UsuarioFactory;
import serverest.model.Carrinho;
import serverest.model.Credenciais;
import serverest.model.Usuario;
import serverest.support.MassaDeTeste;

import static org.hamcrest.Matchers.equalTo;

@Epic("ServeRest")
@Feature("Fluxo de compra")
class FluxoDeCompraTest {

    private final UsuarioClient usuarios = new UsuarioClient();
    private final LoginClient login = new LoginClient();
    private final CarrinhoClient carrinhos = new CarrinhoClient();
    private final ProdutoClient produtos = new ProdutoClient();
    private final MassaDeTeste massa = new MassaDeTeste();

    private String idCliente;
    private String tokenCliente;

    @AfterEach
    void limparMassa() {
        // O carrinho sai primeiro: ele impede a exclusão do produto e do cliente.
        if (tokenCliente != null) {
            carrinhos.cancelarCompra(tokenCliente).then().statusCode(200);
        }
        if (idCliente != null) {
            usuarios.excluir(idCliente).then().statusCode(200);
        }
        massa.limpar();
    }

    @Test
    @DisplayName("Cliente novo deve conseguir se cadastrar, entrar e concluir uma compra")
    void clienteNovoDeveConcluirCompra() {
        // A loja já tem um produto à venda
        String idProduto = massa.produto(ProdutoFactory.comPrecoEEstoque(200, 5), massa.administrador());

        // O cliente se cadastra
        Usuario cliente = UsuarioFactory.comum();
        idCliente = usuarios.cadastrar(cliente).then().statusCode(201).extract().path("_id");

        // Entra na loja
        tokenCliente = login.entrar(new Credenciais(cliente.email(), cliente.password()))
                .then().statusCode(200).extract().path("authorization");

        // Monta o carrinho
        String idCarrinho = carrinhos.criar(Carrinho.com(idProduto, 2), tokenCliente)
                .then().statusCode(201).extract().path("_id");
        carrinhos.buscarPorId(idCarrinho)
                .then()
                .statusCode(200)
                .body("idUsuario", equalTo(idCliente))
                .body("precoTotal", equalTo(400));

        // Conclui a compra
        carrinhos.concluirCompra(tokenCliente)
                .then()
                .statusCode(200)
                .body("message", equalTo("Registro excluído com sucesso"));

        // O estoque reflete a venda
        produtos.buscarPorId(idProduto).then().statusCode(200).body("quantidade", equalTo(3));
    }
}
