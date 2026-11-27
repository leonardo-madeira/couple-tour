package com.gableo.coupletour.dto;

import jakarta.validation.constraints.NotBlank;

public record VinculacaoRequestDTO(
        @NotBlank(message = "Token do parceiro(a) é obrigatório")
        String tokenParceiro) {
}
