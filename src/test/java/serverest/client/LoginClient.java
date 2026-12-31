package serverest.client;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import serverest.config.ApiSpec;
import serverest.model.Credenciais;

import static io.restassured.RestAssured.given;

/** Sabe como chamar a rota /login. */
public class LoginClient {

    private static final String LOGIN = "/login";

    @Step("Fazer login")
    public Response entrar(Credenciais credenciais) {
        return given().spec(ApiSpec.padrao()).body(credenciais).when().post(LOGIN);
    }
}
