package com.gableo.coupletour.controller;

import com.gableo.coupletour.dto.UsuarioResponseDTO;
import com.gableo.coupletour.dto.UsuarioAtualizacaoDTO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.gableo.coupletour.service.UsuarioService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/me")
    public UsuarioResponseDTO meusDados(@RequestAttribute("usuarioId") String usuarioId) {
        return usuarioService.buscarPorPublicId(usuarioId);
    }
    @PutMapping("/me")
    public UsuarioResponseDTO atualizarMeusDados(
            @RequestAttribute("usuarioId") String usuarioId,
            @Valid @RequestBody UsuarioAtualizacaoDTO dto) {
        return usuarioService.atualizar(usuarioId, dto);
    }

}
