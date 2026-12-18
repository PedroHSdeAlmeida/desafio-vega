package com.example.demo.service;

import com.example.demo.entity.Compartimento;
import com.example.demo.entity.NomeCompartimento;
import com.example.demo.entity.TipoIngrediente;
import com.example.demo.exception.RegraNegocioException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class PoliticaArmazenamentoTest {
    private static final Instant AGORA = Instant.parse("2026-12-17T03:00:00Z");
    private final Clock clock = Clock.fixed(AGORA, ZoneId.of("America/Sao_Paulo"));
    private final PoliticaArmazenamento politica = new PoliticaArmazenamento(clock);
    private final Compartimento compartimento = new Compartimento(UUID.randomUUID(), NomeCompartimento.C1);

    @Test
    void permitePreencherExatamenteACapacidadeDeCadaTipo() {
        for (TipoIngrediente tipo : TipoIngrediente.values()) {
            assertThatCode(() -> politica.validarEntrada(compartimento, tipo, BigDecimal.ZERO,
                    tipo.getCapacidade(), AGORA)).doesNotThrowAnyException();
            assertThatThrownBy(() -> politica.validarEntrada(compartimento, tipo, BigDecimal.ONE,
                    tipo.getCapacidade(), AGORA)).isInstanceOf(RegraNegocioException.class)
                    .hasMessageContaining("Capacidade insuficiente");
        }
    }

    @Test
    void bloqueiaTrocaDeTipoEnquantoHaEstoqueMesmoEmOutroDia() {
        compartimento.registrarMovimentacao(TipoIngrediente.SECO, AGORA.minusSeconds(86_400));
        assertThat(politica.aceitaTipo(compartimento, TipoIngrediente.LIQUIDO, BigDecimal.ONE, AGORA)).isFalse();
    }

    @Test
    void bloqueiaTrocaDeTipoNoMesmoDiaMesmoVazio() {
        compartimento.registrarMovimentacao(TipoIngrediente.SECO, AGORA);
        assertThat(politica.espacoDisponivel(compartimento, TipoIngrediente.LIQUIDO, BigDecimal.ZERO, AGORA))
                .isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(politica.espacoDisponivel(compartimento, TipoIngrediente.SECO, BigDecimal.ZERO, AGORA))
                .isEqualByComparingTo("600.000");
        assertThatThrownBy(() -> politica.validarEntrada(compartimento, TipoIngrediente.LIQUIDO,
                BigDecimal.ZERO, BigDecimal.ONE, AGORA)).isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void liberaOutroTipoNaViradaDoDiaLocalComCompartimentoVazio() {
        compartimento.registrarMovimentacao(TipoIngrediente.SECO, AGORA.minusSeconds(1));
        assertThat(politica.espacoDisponivel(compartimento, TipoIngrediente.LIQUIDO, BigDecimal.ZERO, AGORA))
                .isEqualByComparingTo("500.000");
    }

    @Test
    void saidaPodeZerarSaldoMasNaoExcedeEstoque() {
        assertThatCode(() -> politica.validarSaida(new BigDecimal("1.500"), new BigDecimal("1.500")))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> politica.validarSaida(new BigDecimal("1.500"), new BigDecimal("1.501")))
                .isInstanceOf(RegraNegocioException.class).hasMessageContaining("saldo");
    }
}
