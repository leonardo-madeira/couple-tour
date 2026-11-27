package com.gableo.coupletour.controller;

import com.gableo.coupletour.dto.AuthDTO;
import com.gableo.coupletour.dto.TokenDTO;
import com.gableo.coupletour.dto.UsuarioCadastroDTO;
import com.gableo.coupletour.model.Usuario;
import com.gableo.coupletour.service.AuthService;
import com.gableo.coupletour.service.JwtService;
import com.gableo.coupletour.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UsuarioService usuarioService;
    private final JwtService jwtService;

    public AuthController(AuthService authService, UsuarioService usuarioService, JwtService jwtService) {
        this.authService = authService;
        this.usuarioService = usuarioService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public TokenDTO autenticar(@Valid @RequestBody AuthDTO dto) {
        return TokenDTO.bearer(authService.autenticar(dto));
    }

    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    public TokenDTO cadastrar(@Valid @RequestBody UsuarioCadastroDTO dto) {
        Usuario usuario = usuarioService.cadastrar(dto);
        return TokenDTO.bearer(jwtService.gerarToken(usuario));
    }
}
