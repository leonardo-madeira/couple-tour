package com.gableo.coupletour.dto;

import com.gableo.coupletour.model.Categoria;

public record CategoriaDTO(Integer id, String nome) {

    public static CategoriaDTO from(Categoria categoria) {
        return new CategoriaDTO(categoria.getId(), categoria.getNome());
    }
}
