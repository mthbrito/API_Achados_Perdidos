package br.edu.ifpb.api_achados_perdidos.controller;

import br.edu.ifpb.api_achados_perdidos.dto.AuthResponse;
import br.edu.ifpb.api_achados_perdidos.dto.CadastroRequest;
import br.edu.ifpb.api_achados_perdidos.dto.LoginRequest;
import br.edu.ifpb.api_achados_perdidos.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) { this.service = service; }

    @PostMapping("/cadastro")
    public ResponseEntity<AuthResponse> cadastro(@Valid @RequestBody CadastroRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.cadastrar(req));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return service.login(req);
    }
}
