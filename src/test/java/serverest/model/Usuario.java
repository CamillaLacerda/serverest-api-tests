package serverest.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Corpo enviado no cadastro. A API recebe "administrador" como texto: "true" ou "false".
 * Campos nulos não são enviados, o que permite testar campos ausentes.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Usuario(String nome, String email, String password, String administrador) {
}
