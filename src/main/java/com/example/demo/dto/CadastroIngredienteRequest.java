package com.example.demo.dto;

import com.example.demo.entity.TipoIngrediente;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record CadastroIngredienteRequest(
        @NotBlank @Size(max = 120) String nome,
        @NotNull TipoIngrediente tipo,
        @NotNull @DecimalMin("0.001") @Digits(integer = 9, fraction = 3) BigDecimal quantidade,
        @NotNull UUID compartimentoId,
        @NotBlank @Size(max = 120) String responsavel
) {}
