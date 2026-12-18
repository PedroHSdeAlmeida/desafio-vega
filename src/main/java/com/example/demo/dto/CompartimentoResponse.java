package com.example.demo.dto;

import com.example.demo.entity.NomeCompartimento;
import com.example.demo.entity.TipoIngrediente;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record CompartimentoResponse(
        UUID id, NomeCompartimento nome, TipoIngrediente tipoAtual, TipoIngrediente ultimoTipo,
        Instant ultimaMovimentacao, BigDecimal quantidadeAtual,
        Map<TipoIngrediente, BigDecimal> espacoDisponivelPorTipo
) {}
