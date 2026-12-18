package com.example.demo.service;

import com.example.demo.dto.MovimentacaoResponse;
import com.example.demo.exception.RecursoNaoEncontradoException;
import com.example.demo.exception.RegraNegocioException;
import com.example.demo.repository.MovimentacaoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class HistoricoService {
    private final MovimentacaoRepository movimentacoes;

    public HistoricoService(MovimentacaoRepository movimentacoes) {
        this.movimentacoes = movimentacoes;
    }

    public List<MovimentacaoResponse> listar(String sortBy, String order) {
        Sort.Direction direcao;
        try {
            direcao = Sort.Direction.fromString(order);
        } catch (IllegalArgumentException e) {
            throw new RegraNegocioException("order deve ser asc ou desc.");
        }

        Sort sort = switch (sortBy) {
            case "date", "data" -> Sort.by(direcao, "data").and(Sort.by("compartimento.nome"));
            case "compartimento", "compartment" -> Sort.by(direcao, "compartimento.nome")
                    .and(Sort.by(Sort.Direction.DESC, "data"));
            default -> throw new RegraNegocioException("sortBy deve ser date ou compartimento.");
        };
        return movimentacoes.findAll(sort.and(Sort.by("id"))).stream().map(MovimentacaoResponse::de).toList();
    }

    public MovimentacaoResponse buscar(UUID id) {
        return movimentacoes.findById(id).map(MovimentacaoResponse::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Movimentação não encontrada: " + id));
    }
}
