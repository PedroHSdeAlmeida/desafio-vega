package com.example.demo.dto;

import com.example.demo.entity.TipoIngrediente;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ConsultaDisponibilidade(
        @NotNull TipoIngrediente tipo,
        @NotNull @DecimalMin("0.001") @Digits(integer = 9, fraction = 3) BigDecimal quantidade
) {}
