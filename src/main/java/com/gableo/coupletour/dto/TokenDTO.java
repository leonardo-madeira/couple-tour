package com.gableo.coupletour.dto;

public record TokenDTO(String token, String tipo) {

    public static TokenDTO bearer(String token) {
        return new TokenDTO(token, "Bearer");
    }
}
