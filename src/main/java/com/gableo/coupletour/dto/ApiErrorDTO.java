package com.gableo.coupletour.dto;

import java.time.Instant;
import java.util.Map;

public record ApiErrorDTO(
        Instant timestamp,
        int status,
        String erro,
        String mensagem,
        Map<String, String> campos) {

    public static ApiErrorDTO of(int status, String erro, String mensagem) {
        return new ApiErrorDTO(Instant.now(), status, erro, mensagem, null);
    }

    public static ApiErrorDTO of(int status, String erro, String mensagem, Map<String, String> campos) {
        return new ApiErrorDTO(Instant.now(), status, erro, mensagem, campos);
    }
}
