package serverest.factory;

import serverest.model.Usuario;

import java.util.UUID;

/** Cria massa de dados única, para que um teste nunca dependa dos dados de outro. */
public final class UsuarioFactory {

    private UsuarioFactory() {
    }

    public static Usuario comum() {
        return criar("false");
    }

    public static Usuario administrador() {
        return criar("true");
    }

    private static Usuario criar(String administrador) {
        String email = "qa-" + UUID.randomUUID() + "@example.com";
        return new Usuario("Usuário de Teste", email, "senha-de-teste", administrador);
    }
}
