package serverest.model;

/** Corpo enviado no cadastro. A API recebe "administrador" como texto: "true" ou "false". */
public record Usuario(String nome, String email, String password, String administrador) {
}
