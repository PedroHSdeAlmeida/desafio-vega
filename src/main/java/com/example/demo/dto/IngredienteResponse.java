package com.example.demo.dto;

import com.example.demo.entity.Ingrediente;
import com.example.demo.entity.NomeCompartimento;
import com.example.demo.entity.TipoIngrediente;

import java.math.BigDecimal;
import java.util.UUID;

public record IngredienteResponse(
        UUID id, String nome, TipoIngrediente tipo, BigDecimal quantidade, String unidade,
        UUID compartimentoId, NomeCompartimento compartimento
) {
    public static IngredienteResponse de(Ingrediente ingrediente) {
        return new IngredienteResponse(ingrediente.getId(), ingrediente.getNome(), ingrediente.getTipo(),
                ingrediente.getQuantidade(), ingrediente.getTipo().getUnidade(),
                ingrediente.getCompartimento().getId(), ingrediente.getCompartimento().getNome());
    }
}
