package com.example.demo.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import java.math.BigDecimal;
import java.util.Locale;

public enum TipoIngrediente {
    SECO("600.000", "kg"),
    LIQUIDO("500.000", "L"),
    REFRIGERADO("400.000", "kg");

    private final BigDecimal capacidade;
    private final String unidade;

    TipoIngrediente(String capacidade, String unidade) {
        this.capacidade = new BigDecimal(capacidade);
        this.unidade = unidade;
    }

    public BigDecimal getCapacidade() {
        return capacidade;
    }

    public String getUnidade() {
        return unidade;
    }

    @JsonCreator
    public static TipoIngrediente parse(String valor) {
        return switch (valor.trim().toUpperCase(Locale.ROOT)) {
            case "SECO", "SECOS" -> SECO;
            case "LIQUIDO", "LIQUIDOS", "LÍQUIDO", "LÍQUIDOS" -> LIQUIDO;
            case "REFRIGERADO", "REFRIGERADOS" -> REFRIGERADO;
            default -> throw new IllegalArgumentException("Tipo de ingrediente inválido: " + valor);
        };
    }
}
