package br.edu.ifpb.api_achados_perdidos.dto;

import br.edu.ifpb.api_achados_perdidos.model.Usuario;

public record UsuarioResponse(Long id, String nome, String nomeUsuario, String email) {
    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNome(), u.getNomeUsuario(), u.getEmail());
    }
}