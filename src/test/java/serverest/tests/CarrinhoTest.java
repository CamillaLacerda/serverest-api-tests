package serverest.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import serverest.client.CarrinhoClient;
import serverest.client.ProdutoClient;
import serverest.factory.ProdutoFactory;
import serverest.model.Carrinho;
import serverest.support.MassaDeTeste;
import serverest.support.MassaDeTeste.UsuarioLogado;

import static org.hamcrest.Matchers.equalTo;

@Epic("ServeRest")
@Feature("Carrinhos")
class CarrinhoTest {

    private static final int PRECO = 150;
    private static final int ESTOQUE = 10;

    private final CarrinhoClient carrinhos = new CarrinhoClient();
    private final ProdutoClient produtos = new ProdutoClient();
    private final MassaDeTeste massa = new MassaDeTeste();

    private UsuarioLogado cliente;
    private String idProduto;

    @BeforeEach
    void prepararClienteEProduto() {
        cliente = massa.usuarioComum();
        idProduto = massa.produto(ProdutoFactory.comPrecoEEstoque(PRECO, ESTOQUE), massa.administrador());
    }

    @AfterEach
    void limparMassa() {
        massa.limpar();
    }

    @Test
    @DisplayName("Deve criar carrinho com os totais corretos")
    void deveCriarCarrinho() {
        String idCarrinho = carrinhos.criar(Carrinho.com(idProduto, 3), cliente.token())
                .then()
                .statusCode(201)
                .body("message", equalTo("Cadastro realizado com sucesso"))
                .extract().path("_id");

        carrinhos.buscarPorId(idCarrinho)
                .then()
                .statusCode(200)
                .body("precoTotal", equalTo(3 * PRECO))
                .body("quantidadeTotal", equalTo(3))
                .body("idUsuario", equalTo(cliente.id()))
                .body("produtos[0].idProduto", equalTo(idProduto))
                .body("produtos[0].precoUnitario", equalTo(PRECO));
    }

    @Test
    @DisplayName("Criar carrinho deve reservar o estoque do produto")
    void criarCarrinhoDeveReduzirEstoque() {
        criarCarrinhoCom(4);

        validarEstoque(ESTOQUE - 4);
    }

    @Test
    @DisplayName("Não deve criar carrinho com quantidade maior que o estoque")
    void naoDeveUltrapassarEstoque() {
        carrinhos.criar(Carrinho.com(idProduto, ESTOQUE + 1), cliente.token())
                .then()
                .statusCode(400)
                .body("message", equalTo("Produto não possui quantidade suficiente"))
                .body("item.quantidadeEstoque", equalTo(ESTOQUE));

        validarEstoque(ESTOQUE);
    }

    @Test
    @DisplayName("Não deve permitir um segundo carrinho para o mesmo usuário")
    void naoDevePermitirSegundoCarrinho() {
        criarCarrinhoCom(1);

        carrinhos.criar(Carrinho.com(idProduto, 1), cliente.token())
                .then()
                .statusCode(400)
                .body("message", equalTo("Não é permitido ter mais de 1 carrinho"));

        validarEstoque(ESTOQUE - 1);
    }

    @Test
    @DisplayName("Cancelar a compra deve devolver o estoque")
    void cancelarDeveDevolverEstoque() {
        String idCarrinho = criarCarrinhoCom(4);

        carrinhos.cancelarCompra(cliente.token())
                .then()
                .statusCode(200)
                .body("message", equalTo("Registro excluído com sucesso. Estoque dos produtos reabastecido"));

        validarCarrinhoRemovido(idCarrinho);
        validarEstoque(ESTOQUE);
    }

    @Test
    @DisplayName("Concluir a compra deve manter a baixa no estoque")
    void concluirDeveManterBaixaNoEstoque() {
        String idCarrinho = criarCarrinhoCom(4);

        carrinhos.concluirCompra(cliente.token())
                .then()
                .statusCode(200)
                .body("message", equalTo("Registro excluído com sucesso"));

        validarCarrinhoRemovido(idCarrinho);
        validarEstoque(ESTOQUE - 4);
    }

    private String criarCarrinhoCom(int quantidade) {
        return carrinhos.criar(Carrinho.com(idProduto, quantidade), cliente.token())
                .then().statusCode(201).extract().path("_id");
    }

    private void validarEstoque(int esperado) {
        produtos.buscarPorId(idProduto).then().statusCode(200).body("quantidade", equalTo(esperado));
    }

    private void validarCarrinhoRemovido(String idCarrinho) {
        carrinhos.buscarPorId(idCarrinho)
                .then()
                .statusCode(400)
                .body("message", equalTo("Carrinho não encontrado"));
    }
}
