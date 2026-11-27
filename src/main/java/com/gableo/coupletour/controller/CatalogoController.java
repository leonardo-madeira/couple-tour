package com.gableo.coupletour.controller;

import com.gableo.coupletour.dto.CategoriaDTO;
import com.gableo.coupletour.dto.LugarDTO;
import com.gableo.coupletour.dto.PronomeDTO;
import com.gableo.coupletour.service.CatalogoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CatalogoController {

    private final CatalogoService catalogoService;

    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping("/pronomes")
    public List<PronomeDTO> listarPronomes() {
        return catalogoService.listarPronomes();
    }

    @GetMapping("/categorias")
    public List<CategoriaDTO> listarCategorias() {
        return catalogoService.listarCategorias();
    }

    @GetMapping("/lugares")
    public List<LugarDTO> listarLugares(@RequestParam(required = false) String busca) {
        return catalogoService.listarLugares(busca);
    }
}
