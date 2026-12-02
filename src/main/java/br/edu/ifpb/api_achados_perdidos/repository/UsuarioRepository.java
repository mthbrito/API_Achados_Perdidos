package br.edu.ifpb.api_achados_perdidos.repository;

import br.edu.ifpb.api_achados_perdidos.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    boolean existsByEmail(String email);
    boolean existsByNomeUsuarioLower(String nomeUsuarioLower);
    Optional<Usuario> findByEmailOrNomeUsuarioLower(String email, String nomeUsuarioLower);
}
