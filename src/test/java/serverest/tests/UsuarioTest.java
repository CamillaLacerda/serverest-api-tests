package serverest.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import serverest.client.CarrinhoClient;
import serverest.client.UsuarioClient;
import serverest.factory.ProdutoFactory;
import serverest.model.Carrinho;
import serverest.model.Usuario;
import serverest.support.MassaDeTeste;
import serverest.support.MassaDeTeste.UsuarioLogado;

import static org.hamcrest.Matchers.equalTo;

@Epic("ServeRest")
@Feature("Usuários")
class UsuarioTest {

    private final UsuarioClient usuarios = new UsuarioClient();
    private final CarrinhoClient carrinhos = new CarrinhoClient();
    private final MassaDeTeste massa = new MassaDeTeste();

    @AfterEach
    void limparMassa() {
        massa.limpar();
    }

    @Test
    @DisplayName("Não deve cadastrar dois usuários com o mesmo email")
    void naoDeveRepetirEmail() {
        Usuario existente = massa.usuarioComum().dados();
        Usuario repetido = new Usuario("Outra pessoa", existente.email(), "outra-senha", "false");

        usuarios.cadastrar(repetido)
                .then()
                .statusCode(400)
                .body("message", equalTo("Este email já está sendo usado"));
    }

    @Test
    @DisplayName("Deve informar todos os campos obrigatórios ausentes")
    void deveExigirCamposObrigatorios() {
        usuarios.cadastrar(new Usuario(null, null, null, null))
                .then()
                .statusCode(400)
                .body("nome", equalTo("nome é obrigatório"))
                .body("email", equalTo("email é obrigatório"))
                .body("password", equalTo("password é obrigatório"))
                .body("administrador", equalTo("administrador é obrigatório"));
    }

    @Test
    @DisplayName("Deve avisar quando o usuário consultado não existe")
    void deveAvisarUsuarioInexistente() {
        usuarios.buscarPorId("0000000000000000")
                .then()
                .statusCode(400)
                .body("message", equalTo("Usuário não encontrado"));
    }

    @Test
    @DisplayName("Deve alterar os dados de um usuário existente")
    void deveAlterarUsuario() {
        UsuarioLogado usuario = massa.usuarioComum();
        Usuario alterado = new Usuario(
                "Nome Alterado", usuario.dados().email(), usuario.dados().password(), "false");

        usuarios.alterar(usuario.id(), alterado)
                .then()
                .statusCode(200)
                .body("message", equalTo("Registro alterado com sucesso"));

        usuarios.buscarPorId(usuario.id())
                .then()
                .statusCode(200)
                .body("nome", equalTo("Nome Alterado"))
                .body("email", equalTo(usuario.dados().email()));
    }

    @Test
    @DisplayName("Não deve excluir um usuário que tem carrinho")
    void naoDeveExcluirUsuarioComCarrinho() {
        UsuarioLogado admin = massa.administrador();
        UsuarioLogado cliente = massa.usuarioComum();
        String idProduto = massa.produto(ProdutoFactory.comEstoque(5), admin);
        String idCarrinho = carrinhos.criar(Carrinho.com(idProduto, 1), cliente.token())
                .then().statusCode(201).extract().path("_id");

        usuarios.excluir(cliente.id())
                .then()
                .statusCode(400)
                .body("message", equalTo("Não é permitido excluir usuário com carrinho cadastrado"))
                .body("idCarrinho", equalTo(idCarrinho));

        usuarios.buscarPorId(cliente.id()).then().statusCode(200);
    }
}
