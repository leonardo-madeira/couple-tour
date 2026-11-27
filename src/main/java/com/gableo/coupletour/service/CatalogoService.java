package com.gableo.coupletour.service;

import com.gableo.coupletour.dto.CategoriaDTO;
import com.gableo.coupletour.dto.LugarDTO;
import com.gableo.coupletour.dto.PronomeDTO;
import com.gableo.coupletour.repository.CategoriaRepository;
import com.gableo.coupletour.repository.LugarRepository;
import com.gableo.coupletour.repository.PronomeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CatalogoService {

    private final PronomeRepository pronomeRepository;
    private final CategoriaRepository categoriaRepository;
    private final LugarRepository lugarRepository;

    public CatalogoService(PronomeRepository pronomeRepository,
                           CategoriaRepository categoriaRepository,
                           LugarRepository lugarRepository) {
        this.pronomeRepository = pronomeRepository;
        this.categoriaRepository = categoriaRepository;
        this.lugarRepository = lugarRepository;
    }

    public List<PronomeDTO> listarPronomes() {
        return pronomeRepository.findAll().stream().map(PronomeDTO::from).toList();
    }

    public List<CategoriaDTO> listarCategorias() {
        return categoriaRepository.findAll().stream().map(CategoriaDTO::from).toList();
    }

    public List<LugarDTO> listarLugares(String busca) {
        var lugares = busca == null || busca.isBlank()
                ? lugarRepository.findAllWithCategoria()
                : lugarRepository.buscarPorNomeOuCategoria(busca);
        return lugares.stream().map(LugarDTO::from).toList();
    }
}
