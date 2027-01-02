package serverest.config;

import com.atlassian.oai.validator.OpenApiInteractionValidator;
import com.atlassian.oai.validator.report.LevelResolver;
import com.atlassian.oai.validator.report.ValidationReport;
import com.atlassian.oai.validator.restassured.OpenApiValidationFilter;
import com.atlassian.oai.validator.whitelist.ValidationErrorsWhitelist;
import com.atlassian.oai.validator.whitelist.rule.WhitelistRule;
import io.swagger.v3.oas.models.PathItem.HttpMethod;

import static com.atlassian.oai.validator.whitelist.rule.WhitelistRules.allOf;
import static com.atlassian.oai.validator.whitelist.rule.WhitelistRules.isResponse;
import static com.atlassian.oai.validator.whitelist.rule.WhitelistRules.messageContainsRegexp;
import static com.atlassian.oai.validator.whitelist.rule.WhitelistRules.messageHasKey;
import static com.atlassian.oai.validator.whitelist.rule.WhitelistRules.methodIs;
import static com.atlassian.oai.validator.whitelist.rule.WhitelistRules.pathContainsSubstring;
import static com.atlassian.oai.validator.whitelist.rule.WhitelistRules.responseStatusIs;

/**
 * Confere cada resposta com o Swagger que a própria API publica: a rota e o
 * status precisam estar documentados, e o corpo só pode ter os campos descritos.
 */
final class ContratoSwagger {

    private ContratoSwagger() {
    }

    static OpenApiValidationFilter filtro() {
        return Carregado.FILTRO;
    }

    /** Lê o Swagger uma vez só, na primeira requisição. */
    private static final class Carregado {

        private static final OpenApiValidationFilter FILTRO = new OpenApiValidationFilter(
                OpenApiInteractionValidator
                        .createForSpecificationUrl(ApiSpec.BASE_URL + "/swagger.json")
                        .withLevelResolver(rotasERespostas())
                        .withWhitelist(divergenciasConhecidas())
                        .build());
    }

    /**
     * Vários testes enviam dados inválidos de propósito, então os dados da requisição
     * não são validados. Já chamar uma rota que não está no Swagger continua sendo erro.
     */
    private static LevelResolver rotasERespostas() {
        return LevelResolver.create()
                .withLevel("validation.request", ValidationReport.Level.IGNORE)
                .withLevel("validation.request.path.missing", ValidationReport.Level.ERROR)
                .withLevel("validation.request.operation.notAllowed", ValidationReport.Level.ERROR)
                .build();
    }

    /** Pontos em que a API e o Swagger não combinam, descritos em docs/divergencias-swagger.md. */
    private static ValidationErrorsWhitelist divergenciasConhecidas() {
        return ValidationErrorsWhitelist.create()
                .withRule("DIV-01", campoForaDoSwagger(HttpMethod.DELETE, "/produtos/", "idCarrinhos"))
                .withRule("DIV-02", campoForaDoSwagger(HttpMethod.POST, "/usuarios", "nome|email|password|administrador"))
                .withRule("DIV-03", campoForaDoSwagger(HttpMethod.POST, "/produtos", "preco|quantidade"))
                .withRule("DIV-04", campoForaDoSwagger(HttpMethod.POST, "/carrinhos", "item"));
    }

    /** Aceita só os campos informados, só nas respostas 400 daquela rota. */
    private static WhitelistRule campoForaDoSwagger(HttpMethod metodo, String rota, String campos) {
        return allOf(
                isResponse(),
                methodIs(metodo),
                pathContainsSubstring(rota),
                responseStatusIs(400),
                messageHasKey("validation.response.body.schema.additionalProperties"),
                messageContainsRegexp("'(" + campos + ")'"));
    }
}
