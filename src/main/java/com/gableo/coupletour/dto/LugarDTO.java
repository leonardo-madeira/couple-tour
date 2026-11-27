package com.gableo.coupletour.dto;

import com.gableo.coupletour.model.Lugar;

public record LugarDTO(Long id, String publicId, String nome, CategoriaDTO categoria) {

    public static LugarDTO from(Lugar lugar) {
        return new LugarDTO(lugar.getId(), lugar.getPublicId(), lugar.getNome(), CategoriaDTO.from(lugar.getCategoria()));
    }
}
