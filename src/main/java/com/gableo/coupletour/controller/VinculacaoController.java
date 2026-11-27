package com.gableo.coupletour.controller;

import com.gableo.coupletour.dto.VinculacaoRequestDTO;
import com.gableo.coupletour.dto.VinculacaoStatusDTO;
import com.gableo.coupletour.service.VinculacaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vinculacao")
public class VinculacaoController {

    private final VinculacaoService vinculacaoService;

    public VinculacaoController(VinculacaoService vinculacaoService) {
        this.vinculacaoService = vinculacaoService;
    }

    @GetMapping
    public VinculacaoStatusDTO status(@RequestAttribute("usuarioId") String usuarioId) {
        return vinculacaoService.getStatus(usuarioId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VinculacaoStatusDTO vincular(@RequestAttribute("usuarioId") String usuarioId,
                                        @Valid @RequestBody VinculacaoRequestDTO dto) {
        vinculacaoService.vincular(usuarioId, dto.tokenParceiro());
        return vinculacaoService.getStatus(usuarioId);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desvincular(@RequestAttribute("usuarioId") String usuarioId) {
        vinculacaoService.desvincular(usuarioId);
    }
}
