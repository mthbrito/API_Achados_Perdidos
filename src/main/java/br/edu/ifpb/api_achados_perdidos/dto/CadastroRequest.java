package br.edu.ifpb.api_achados_perdidos.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CadastroRequest(
        @NotBlank @Size(max = 100) String nome,
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9._]{3,20}$") String nomeUsuario,
        @NotBlank @Email @Size(max = 120) String email,
        @NotBlank @Size(min = 6, max = 72) String senha
) {
}
