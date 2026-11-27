package com.gableo.coupletour.controller;

import com.gableo.coupletour.dto.CasalPageEditDTO;
import com.gableo.coupletour.dto.CasalPageViewDTO;
import com.gableo.coupletour.service.CasalPageService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/api/casais")
public class CasalPageController {

    private final CasalPageService casalPageService;

    public CasalPageController(CasalPageService casalPageService) {
        this.casalPageService = casalPageService;
    }

    @GetMapping("/me")
    public CasalPageViewDTO meuPerfil(@RequestAttribute("usuarioId") String usuarioId) {
        return casalPageService.carregarPerfilPublico(usuarioId, usuarioId);
    }

    @GetMapping("/me/respostas")
    public CasalPageEditDTO minhasRespostas(@RequestAttribute("usuarioId") String usuarioId) {
        return casalPageService.carregarDadosEdicao(usuarioId);
    }

    @PutMapping(value = "/me/respostas", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CasalPageEditDTO salvarRespostas(@RequestAttribute("usuarioId") String usuarioId,
                                            @ModelAttribute CasalPageEditDTO dto) throws IOException {
        casalPageService.salvarRespostas(usuarioId, dto);
        return casalPageService.carregarDadosEdicao(usuarioId);
    }

    @GetMapping("/{publicId}")
    public CasalPageViewDTO verPerfil(@RequestAttribute("usuarioId") String usuarioId,
                                      @PathVariable String publicId) {
        return casalPageService.carregarPerfilPublico(publicId, usuarioId);
    }

    @PostMapping("/{publicId}/seguidores")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void seguir(@RequestAttribute("usuarioId") String usuarioId,
                       @PathVariable String publicId) {
        casalPageService.seguir(usuarioId, publicId);
    }

    @DeleteMapping("/{publicId}/seguidores")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deixarDeSeguir(@RequestAttribute("usuarioId") String usuarioId,
                               @PathVariable String publicId) {
        casalPageService.deixarDeSeguir(usuarioId, publicId);
    }
}
