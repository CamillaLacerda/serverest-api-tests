package serverest.config;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/** Configuração comum a todas as requisições: endereço, formato e relatório. */
public final class ApiSpec {

    static final String BASE_URL = System.getProperty("base.url", "http://localhost:3000");

    private ApiSpec() {
    }

    public static RequestSpecification padrao() {
        return base().build();
    }

    /** O token já vem do login com o prefixo "Bearer". */
    public static RequestSpecification autenticada(String token) {
        return base().addHeader("Authorization", token).build();
    }

    private static RequestSpecBuilder base() {
        return new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .setContentType(ContentType.JSON)
                .addFilter(new AllureRestAssured())
                .addFilter(ContratoSwagger.filtro());
    }
}
