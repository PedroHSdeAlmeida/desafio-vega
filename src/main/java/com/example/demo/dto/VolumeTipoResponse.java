package com.example.demo.dto;

import com.example.demo.entity.TipoIngrediente;

import java.math.BigDecimal;

public record VolumeTipoResponse(TipoIngrediente type, BigDecimal totalQuantity, String unidade) {}
