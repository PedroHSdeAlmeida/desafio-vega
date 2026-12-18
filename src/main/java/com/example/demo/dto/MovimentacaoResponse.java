package com.example.demo.dto;

import com.example.demo.entity.Movimentacao;
import com.example.demo.entity.NomeCompartimento;
import com.example.demo.entity.TipoIngrediente;
import com.example.demo.entity.TipoOperacao;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record MovimentacaoResponse(
        UUID id, UUID ingredienteId, String ingrediente, UUID compartimentoId, NomeCompartimento compartimento,
        TipoIngrediente tipoIngrediente, TipoOperacao operacao, BigDecimal quantidade,
        String unidade, Instant data, String responsavel
) {
    public static MovimentacaoResponse de(Movimentacao movimento) {
        return new MovimentacaoResponse(movimento.getId(), movimento.getIngrediente().getId(),
                movimento.getIngrediente().getNome(), movimento.getCompartimento().getId(),
                movimento.getCompartimento().getNome(), movimento.getTipoIngrediente(),
                movimento.getOperacao(), movimento.getQuantidade(), movimento.getTipoIngrediente().getUnidade(),
                movimento.getData(), movimento.getResponsavel());
    }
}
