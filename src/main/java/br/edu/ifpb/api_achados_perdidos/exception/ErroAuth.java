package br.edu.ifpb.api_achados_perdidos.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErroAuth {
    CREDENCIAIS_INVALIDAS(HttpStatus.UNAUTHORIZED, "E-mail/usuário ou senha incorretos"),
    EMAIL_EM_USO(HttpStatus.CONFLICT, "Este e-mail já está cadastrado"),
    USUARIO_EM_USO(HttpStatus.CONFLICT, "Este nome de usuário já está em uso"),
    VALIDACAO(HttpStatus.BAD_REQUEST, "Dados inválidos");

    private final HttpStatus status;
    private final String mensagem;

    ErroAuth(HttpStatus status, String mensagem) {
        this.status = status;
        this.mensagem = mensagem;
    }

}