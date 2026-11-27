package com.gableo.coupletour.controller;

import com.gableo.coupletour.dto.PostagemDTO;
import com.gableo.coupletour.service.PostagemService;
import jakarta.validation.Valid;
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
@RequestMapping("/api/postagens")
public class PostagemController {

    private final PostagemService postagemService;

    public PostagemController(PostagemService postagemService) {
        this.postagemService = postagemService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public PostagemDTO criar(@RequestAttribute("usuarioId") String usuarioId,
                             @Valid @ModelAttribute PostagemDTO postagemDTO) throws IOException {
        postagemService.criarPostagem(usuarioId, postagemDTO);
        return postagemService.carregarParaEdicao(usuarioId, postagemDTO.getLugarId());
    }

    @GetMapping("/{lugarId}")
    public PostagemDTO buscar(@RequestAttribute("usuarioId") String usuarioId,
                              @PathVariable Long lugarId) {
        return postagemService.carregarParaEdicao(usuarioId, lugarId);
    }

    @PutMapping(value = "/{lugarId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public PostagemDTO atualizar(@RequestAttribute("usuarioId") String usuarioId,
                                 @PathVariable Long lugarId,
                                 @ModelAttribute PostagemDTO postagemDTO) throws IOException {
        postagemService.atualizarPostagem(usuarioId, lugarId, postagemDTO);
        return postagemService.carregarParaEdicao(usuarioId, lugarId);
    }

    @DeleteMapping("/{lugarId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@RequestAttribute("usuarioId") String usuarioId,
                        @PathVariable Long lugarId) {
        postagemService.deletarPostagem(usuarioId, lugarId);
    }
}
