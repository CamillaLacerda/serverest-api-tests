package serverest.support;

import io.qameta.allure.Step;
import serverest.client.CarrinhoClient;
import serverest.client.LoginClient;
import serverest.client.ProdutoClient;
import serverest.client.UsuarioClient;
import serverest.factory.UsuarioFactory;
import serverest.model.Credenciais;
import serverest.model.Produto;
import serverest.model.Usuario;

import java.util.ArrayList;
import java.util.List;

/**
 * Prepara o que os testes precisam ter antes de começar e apaga tudo no final.
 * Falhas aqui são de preparação, não do comportamento que o teste verifica.
 */
public class MassaDeTeste {

    /** Usuário já cadastrado e com login feito. */
    public record UsuarioLogado(String id, Usuario dados, String token) {
    }

    private record ProdutoCriado(String id, String token) {
    }

    private final UsuarioClient usuarios = new UsuarioClient();
    private final LoginClient login = new LoginClient();
    private final ProdutoClient produtos = new ProdutoClient();
    private final CarrinhoClient carrinhos = new CarrinhoClient();

    private final List<UsuarioLogado> usuariosCriados = new ArrayList<>();
    private final List<ProdutoCriado> produtosCriados = new ArrayList<>();

    @Step("Preparar usuário comum logado")
    public UsuarioLogado usuarioComum() {
        return cadastrarELogar(UsuarioFactory.comum());
    }

    @Step("Preparar administrador logado")
    public UsuarioLogado administrador() {
        return cadastrarELogar(UsuarioFactory.administrador());
    }

    @Step("Preparar produto cadastrado")
    public String produto(Produto produto, UsuarioLogado administrador) {
        String id = produtos.cadastrar(produto, administrador.token())
                .then().statusCode(201).extract().path("_id");
        registrarProduto(id, administrador);
        return id;
    }

    /**
     * Para produtos criados pelo próprio teste: garante que também sejam apagados.
     * O id é nulo quando a API recusa o cadastro, e aí não há o que apagar.
     */
    public void registrarProduto(String id, UsuarioLogado administrador) {
        if (id != null) {
            produtosCriados.add(new ProdutoCriado(id, administrador.token()));
        }
    }

    /**
     * A ordem importa: a API não exclui produto nem usuário ligados a um carrinho,
     * e excluir produto exige que o administrador ainda exista.
     */
    @Step("Apagar a massa do teste")
    public void limpar() {
        usuariosCriados.forEach(u -> carrinhos.cancelarCompra(u.token()).then().statusCode(200));
        produtosCriados.forEach(p -> produtos.excluir(p.id(), p.token()).then().statusCode(200));
        usuariosCriados.forEach(u -> usuarios.excluir(u.id()).then().statusCode(200));
    }

    private UsuarioLogado cadastrarELogar(Usuario usuario) {
        String id = usuarios.cadastrar(usuario).then().statusCode(201).extract().path("_id");
        String token = login.entrar(new Credenciais(usuario.email(), usuario.password()))
                .then().statusCode(200).extract().path("authorization");
        UsuarioLogado logado = new UsuarioLogado(id, usuario, token);
        usuariosCriados.add(logado);
        return logado;
    }
}
