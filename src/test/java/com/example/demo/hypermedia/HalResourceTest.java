package com.example.demo.hypermedia;

import com.example.demo.dto.IngredienteResponse;
import com.example.demo.entity.NomeCompartimento;
import com.example.demo.entity.TipoIngrediente;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class HalResourceTest {
    @Test
    void serializaOsDadosEHypermediaNoMesmoNivel() {
        UUID id = UUID.randomUUID();
        var dados = new IngredienteResponse(id, "Farinha", TipoIngrediente.SECO,
                new BigDecimal("100.125"), "kg", UUID.randomUUID(), NomeCompartimento.C1);
        var recurso = new HalResource<>(dados, Map.of("self", new HalLink("/ingredientes/" + id)));
        var mapper = JsonMapper.builder().build();
        var json = mapper.readTree(mapper.writeValueAsString(recurso));

        assertThat(json.get("id").asText()).isEqualTo(id.toString());
        assertThat(json.get("quantidade").decimalValue()).isEqualByComparingTo("100.125");
        assertThat(json.at("/_links/self/href").asText()).isEqualTo("/ingredientes/" + id);
    }
}
