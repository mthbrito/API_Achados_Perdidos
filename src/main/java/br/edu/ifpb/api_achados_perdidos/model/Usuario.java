package br.edu.ifpb.api_achados_perdidos.model;

import jakarta.persistence.*;
import lombok.Getter;

@Getter
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, length = 20)
    private String nomeUsuario;

    @Column(nullable = false, unique = true, length = 20)
    private String nomeUsuarioLower;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(nullable = false)
    private String senhaHash; // BCrypt (já inclui o salt)

    protected Usuario() {}

    public Usuario(String nome, String nomeUsuario, String email, String senhaHash) {
        this.nome = nome;
        this.nomeUsuario = nomeUsuario;
        this.nomeUsuarioLower = nomeUsuario.toLowerCase();
        this.email = email;
        this.senhaHash = senhaHash;
    }
}
