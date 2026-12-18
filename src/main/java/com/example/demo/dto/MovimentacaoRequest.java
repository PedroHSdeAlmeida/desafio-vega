package com.example.demo.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record MovimentacaoRequest(
        @NotNull @DecimalMin("0.001") @Digits(integer = 9, fraction = 3) BigDecimal quantidade,
        @NotBlank @Size(max = 120) String responsavel
) {}
