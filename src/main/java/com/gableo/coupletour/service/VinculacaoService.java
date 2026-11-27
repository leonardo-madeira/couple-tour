package com.gableo.coupletour.service;

import com.gableo.coupletour.exception.ConflitoException;
import com.gableo.coupletour.exception.RecursoNaoEncontradoException;
import com.gableo.coupletour.exception.RegraNegocioException;
import com.gableo.coupletour.dto.VinculacaoStatusDTO;
import com.gableo.coupletour.model.Relacionamento;
import com.gableo.coupletour.model.Usuario;
import com.gableo.coupletour.repository.RelacionamentoRepository;
import com.gableo.coupletour.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VinculacaoService {

    private final UsuarioRepository usuarioRepository;
    private final RelacionamentoRepository relacionamentoRepository;

    public VinculacaoService(UsuarioRepository usuarioRepository, RelacionamentoRepository relacionamentoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.relacionamentoRepository = relacionamentoRepository;
    }

    @Transactional
    public void vincular(String userPublicId, String tokenParceiro) {
        Usuario usuarioA = usuarioRepository.findByPublicId(userPublicId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));

        if (usuarioA.getUniqueToken().equalsIgnoreCase(tokenParceiro)) {
            throw new RegraNegocioException("Você não pode se vincular a si mesmo.");
        }

        Usuario usuarioB = usuarioRepository.findByUniqueToken(tokenParceiro)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Token do parceiro(a) não encontrado."));

        if (relacionamentoRepository.existsAtivoByUser(usuarioA)) {
            throw new ConflitoException("Você já possui um relacionamento ativo.");
        }

        if (relacionamentoRepository.existsAtivoByUser(usuarioB)) {
            throw new ConflitoException("O(a) parceiro(a) já possui um relacionamento ativo.");
        }

        Relacionamento rel = new Relacionamento();
        if (usuarioA.getId() < usuarioB.getId()) {
            rel.setUsuarioA(usuarioA);
            rel.setUsuarioB(usuarioB);
        } else {
            rel.setUsuarioA(usuarioB);
            rel.setUsuarioB(usuarioA);
        }

        relacionamentoRepository.save(rel);
    }

    @Transactional(readOnly = true)
    public VinculacaoStatusDTO getStatus(String userPublicId) {
        Usuario usuario = usuarioRepository.findByPublicId(userPublicId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));

        return relacionamentoRepository.findAtivoByUser(usuario)
                .map(rel -> {
                    Usuario parceiro = rel.getUsuarioA().getId().equals(usuario.getId()) ? rel.getUsuarioB() : rel.getUsuarioA();
                    return new VinculacaoStatusDTO(usuario.getUniqueToken(), true,
                            new VinculacaoStatusDTO.Parceiro(parceiro.getPublicId(), parceiro.getNome()));
                })
                .orElseGet(() -> new VinculacaoStatusDTO(usuario.getUniqueToken(), false, null));
    }

    public java.util.Optional<Relacionamento> getRelacionamentoAtivo(String userPublicId) {
        return usuarioRepository.findByPublicId(userPublicId)
                .flatMap(relacionamentoRepository::findAtivoByUser);
    }

    @Transactional
    public void desvincular(String userPublicId) {
        Relacionamento rel = getRelacionamentoAtivo(userPublicId)
                .orElseThrow(() -> new RegraNegocioException("Você não possui um relacionamento ativo para desvincular."));
        rel.setRelacionamentoAtivo(false);
        relacionamentoRepository.save(rel);
    }
}
