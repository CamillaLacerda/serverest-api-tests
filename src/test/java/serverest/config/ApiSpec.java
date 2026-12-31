package serverest.config;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/** Configuração comum a todas as requisições: endereço, formato e relatório. */
public final class ApiSpec {

    private static final String BASE_URL = System.getProperty("base.url", "http://localhost:3000");

    private ApiSpec() {
    }

    public static RequestSpecification padrao() {
        return new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .setContentType(ContentType.JSON)
                .addFilter(new AllureRestAssured())
                .build();
    }
}
