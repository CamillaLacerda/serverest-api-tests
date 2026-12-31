package serverest.client;

import serverest.config.ApiSpec;
import serverest.model.Usuario;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/**
 * Sabe COMO chamar a rota /usuarios. Não faz validações: quem decide o que é
 * esperado é o teste, e por isso o mesmo método serve para sucesso e erro.
 */
public class UsuarioClient {

    private static final String USUARIOS = "/usuarios";
    private static final String USUARIO_POR_ID = "/usuarios/{id}";

    @Step("Cadastrar usuário")
    public Response cadastrar(Usuario usuario) {
        return given().spec(ApiSpec.padrao()).body(usuario).when().post(USUARIOS);
    }

    @Step("Buscar usuário {id}")
    public Response buscarPorId(String id) {
        return given().spec(ApiSpec.padrao()).pathParam("id", id).when().get(USUARIO_POR_ID);
    }

    @Step("Alterar usuário {id}")
    public Response alterar(String id, Usuario usuario) {
        return given().spec(ApiSpec.padrao()).pathParam("id", id).body(usuario).when().put(USUARIO_POR_ID);
    }

    @Step("Excluir usuário {id}")
    public Response excluir(String id) {
        return given().spec(ApiSpec.padrao()).pathParam("id", id).when().delete(USUARIO_POR_ID);
    }
}
