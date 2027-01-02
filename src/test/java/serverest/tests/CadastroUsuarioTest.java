package serverest.tests;

import serverest.client.UsuarioClient;
import serverest.factory.UsuarioFactory;
import serverest.model.Usuario;
import com.github.fge.jsonschema.main.JsonSchemaFactory;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;

@Epic("ServeRest")
@Feature("Usuários")
class CadastroUsuarioTest {

    private final UsuarioClient usuarios = new UsuarioClient();
    private String idCriado;

    // Cada teste apaga o que criou, mesmo quando falha no meio do caminho.
    @AfterEach
    void limparMassa() {
        if (idCriado != null) {
            usuarios.excluir(idCriado).then().statusCode(200);
        }
    }

    @Test
    @DisplayName("Deve cadastrar um usuário e permitir consultá-lo pelo id")
    void deveCadastrarUsuario() {
        // Preparação
        Usuario usuario = UsuarioFactory.comum();

        // Ação
        Response resposta = usuarios.cadastrar(usuario);
        idCriado = resposta.path("_id"); // guardado antes de validar, para a limpeza sempre funcionar

        resposta.then()
                .statusCode(201)
                .body("message", equalTo("Cadastro realizado com sucesso"));

        // Validação: a mensagem de sucesso não basta, o usuário precisa estar gravado
        usuarios.buscarPorId(idCriado)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/usuario.json")
                        .using(JsonSchemaFactory.byDefault()))
                .body("nome", equalTo(usuario.nome()))
                .body("email", equalTo(usuario.email()))
                .body("administrador", equalTo("false"));
    }
}
