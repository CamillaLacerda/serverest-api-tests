package serverest.client;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import serverest.config.ApiSpec;
import serverest.model.Produto;

import static io.restassured.RestAssured.given;

/** Sabe como chamar a rota /produtos. Só a consulta dispensa autenticação. */
public class ProdutoClient {

    private static final String PRODUTOS = "/produtos";
    private static final String PRODUTO_POR_ID = "/produtos/{id}";

    @Step("Cadastrar produto")
    public Response cadastrar(Produto produto, String token) {
        return given().spec(ApiSpec.autenticada(token)).body(produto).when().post(PRODUTOS);
    }

    @Step("Cadastrar produto sem token")
    public Response cadastrarSemToken(Produto produto) {
        return given().spec(ApiSpec.padrao()).body(produto).when().post(PRODUTOS);
    }

    @Step("Buscar produto {id}")
    public Response buscarPorId(String id) {
        return given().spec(ApiSpec.padrao()).pathParam("id", id).when().get(PRODUTO_POR_ID);
    }

    @Step("Excluir produto {id}")
    public Response excluir(String id, String token) {
        return given().spec(ApiSpec.autenticada(token)).pathParam("id", id).when().delete(PRODUTO_POR_ID);
    }
}
