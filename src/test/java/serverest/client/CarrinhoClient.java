package serverest.client;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import serverest.config.ApiSpec;
import serverest.model.Carrinho;

import static io.restassured.RestAssured.given;

/** Sabe como chamar a rota /carrinhos. A API identifica o dono do carrinho pelo token. */
public class CarrinhoClient {

    private static final String CARRINHOS = "/carrinhos";

    @Step("Criar carrinho")
    public Response criar(Carrinho carrinho, String token) {
        return given().spec(ApiSpec.autenticada(token)).body(carrinho).when().post(CARRINHOS);
    }

    @Step("Buscar carrinho {id}")
    public Response buscarPorId(String id) {
        return given().spec(ApiSpec.padrao()).pathParam("id", id).when().get(CARRINHOS + "/{id}");
    }

    @Step("Concluir compra")
    public Response concluirCompra(String token) {
        return given().spec(ApiSpec.autenticada(token)).when().delete(CARRINHOS + "/concluir-compra");
    }

    @Step("Cancelar compra")
    public Response cancelarCompra(String token) {
        return given().spec(ApiSpec.autenticada(token)).when().delete(CARRINHOS + "/cancelar-compra");
    }
}
