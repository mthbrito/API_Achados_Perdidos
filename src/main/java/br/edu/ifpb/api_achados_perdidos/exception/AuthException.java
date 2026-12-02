package br.edu.ifpb.api_achados_perdidos.exception;

import lombok.Getter;

@Getter
public class AuthException extends RuntimeException {
    private final ErroAuth erro;

    public AuthException(ErroAuth erro) {
        super(erro.name());
        this.erro = erro;
    }
}
