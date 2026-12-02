package br.edu.ifpb.api_achados_perdidos.service;

import br.edu.ifpb.api_achados_perdidos.dto.AuthResponse;
import br.edu.ifpb.api_achados_perdidos.dto.CadastroRequest;
import br.edu.ifpb.api_achados_perdidos.dto.LoginRequest;
import br.edu.ifpb.api_achados_perdidos.dto.UsuarioResponse;
import br.edu.ifpb.api_achados_perdidos.exception.AuthException;
import br.edu.ifpb.api_achados_perdidos.exception.ErroAuth;
import br.edu.ifpb.api_achados_perdidos.model.Usuario;
import br.edu.ifpb.api_achados_perdidos.repository.UsuarioRepository;
import br.edu.ifpb.api_achados_perdidos.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UsuarioRepository repo, PasswordEncoder encoder, JwtService jwt) {
        this.repo = repo;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @Transactional
    public AuthResponse cadastrar(CadastroRequest req) {
        String email = req.email().trim().toLowerCase();
        String usuario = req.nomeUsuario().trim();

        if (repo.existsByEmail(email)) throw new AuthException(ErroAuth.EMAIL_EM_USO);
        if (repo.existsByNomeUsuarioLower(usuario.toLowerCase())) throw new AuthException(ErroAuth.USUARIO_EM_USO);

        Usuario novo = repo.save(new Usuario(
                req.nome().trim(), usuario, email, encoder.encode(req.senha())));
        return resposta(novo);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        String alvo = req.login().trim().toLowerCase();
        Usuario usuario = repo.findByEmailOrNomeUsuarioLower(alvo, alvo)
                .filter(u -> encoder.matches(req.senha(), u.getSenhaHash()))
                .orElseThrow(() -> new AuthException(ErroAuth.CREDENCIAIS_INVALIDAS));
        return resposta(usuario);
    }

    private AuthResponse resposta(Usuario u) {
        return new AuthResponse(jwt.gerar(u), UsuarioResponse.de(u));
    }
}
