package com.gableo.coupletour.dto;

import com.gableo.coupletour.model.Pronome;

public record PronomeDTO(Integer id, String terceiraPessoa, String posse, String textoExibicao) {

    public static PronomeDTO from(Pronome pronome) {
        return new PronomeDTO(pronome.getId(), pronome.getTerceiraPessoa(), pronome.getPosse(), pronome.getTextoExibicao());
    }
}
