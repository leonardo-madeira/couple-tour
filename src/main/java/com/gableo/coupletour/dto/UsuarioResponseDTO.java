package com.gableo.coupletour.dto;

import com.gableo.coupletour.model.Usuario;

import java.time.LocalDate;

public record UsuarioResponseDTO(
        String publicId,
        String nome,
        String email,
        LocalDate dataNascimento,
        Integer pronomeId,
        String uniqueToken) {

    public static UsuarioResponseDTO from(Usuario usuario) {
        return new UsuarioResponseDTO(
                usuario.getPublicId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getDataNascimento(),
                usuario.getPronome() != null ? usuario.getPronome().getId() : null,
                usuario.getUniqueToken());
    }
}
