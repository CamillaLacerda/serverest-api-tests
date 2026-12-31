package serverest.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import serverest.client.LoginClient;
import serverest.model.Credenciais;
import serverest.model.Usuario;
import serverest.support.MassaDeTeste;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.startsWith;

@Epic("ServeRest")
@Feature("Login")
class LoginTest {

    private static final String CREDENCIAIS_INVALIDAS = "Email e/ou senha inválidos";

    private final LoginClient login = new LoginClient();
    private final MassaDeTeste massa = new MassaDeTeste();

    @AfterEach
    void limparMassa() {
        massa.limpar();
    }

    @Test
    @DisplayName("Deve devolver um token quando os dados são válidos")
    void deveFazerLogin() {
        Usuario usuario = massa.usuarioComum().dados();

        login.entrar(new Credenciais(usuario.email(), usuario.password()))
                .then()
                .statusCode(200)
                .body("message", equalTo("Login realizado com sucesso"))
                .body("authorization", startsWith("Bearer "));
    }

    @Test
    @DisplayName("Não deve fazer login com senha incorreta")
    void naoDeveAceitarSenhaIncorreta() {
        Usuario usuario = massa.usuarioComum().dados();

        login.entrar(new Credenciais(usuario.email(), "outra-senha"))
                .then()
                .statusCode(401)
                .body("message", equalTo(CREDENCIAIS_INVALIDAS))
                .body("$", not(hasKey("authorization")));
    }

    // A mensagem é a mesma da senha incorreta: a API não revela quais emails existem.
    @Test
    @DisplayName("Não deve fazer login com email não cadastrado")
    void naoDeveAceitarEmailNaoCadastrado() {
        login.entrar(new Credenciais("qa-inexistente@example.com", "qualquer-senha"))
                .then()
                .statusCode(401)
                .body("message", equalTo(CREDENCIAIS_INVALIDAS))
                .body("$", not(hasKey("authorization")));
    }

    @Test
    @DisplayName("Deve exigir email e senha")
    void deveExigirEmailESenha() {
        login.entrar(new Credenciais(null, null))
                .then()
                .statusCode(400)
                .body("email", equalTo("email é obrigatório"))
                .body("password", equalTo("password é obrigatório"));
    }

    @Test
    @DisplayName("Deve recusar email em formato inválido")
    void deveRecusarEmailInvalido() {
        login.entrar(new Credenciais("email-sem-arroba", "qualquer-senha"))
                .then()
                .statusCode(400)
                .body("email", equalTo("email deve ser um email válido"));
    }
}
