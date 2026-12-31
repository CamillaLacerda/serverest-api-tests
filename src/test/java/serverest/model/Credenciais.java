package serverest.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Corpo enviado no login. Campos nulos não são enviados. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Credenciais(String email, String password) {
}
