package com.gableo.coupletour.dto;

public record VinculacaoStatusDTO(
        String uniqueToken,
        boolean vinculado,
        Parceiro parceiro) {

    public record Parceiro(String publicId, String nome) {
    }
}
