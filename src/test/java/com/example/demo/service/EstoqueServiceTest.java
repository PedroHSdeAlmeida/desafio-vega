package com.example.demo.service;

import com.example.demo.dto.CadastroIngredienteRequest;
import com.example.demo.dto.MovimentacaoRequest;
import com.example.demo.entity.*;
import com.example.demo.exception.RegraNegocioException;
import com.example.demo.repository.CompartimentoRepository;
import com.example.demo.repository.IngredienteRepository;
import com.example.demo.repository.MovimentacaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class EstoqueServiceTest {
    private final IngredienteRepository ingredientes = mock(IngredienteRepository.class);
    private final CompartimentoRepository compartimentos = mock(CompartimentoRepository.class);
    private final MovimentacaoRepository movimentacoes = mock(MovimentacaoRepository.class);
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-17T12:00:00Z"), ZoneId.of("America/Sao_Paulo"));
    private final EstoqueService service = new EstoqueService(ingredientes, compartimentos, movimentacoes,
            new PoliticaArmazenamento(clock), clock);
    private final Compartimento compartimento = new Compartimento(UUID.randomUUID(), NomeCompartimento.C1);

    @BeforeEach
    void preparar() {
        when(compartimentos.bloquearPorId(compartimento.getId())).thenReturn(Optional.of(compartimento));
        when(ingredientes.save(any(Ingrediente.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(movimentacoes.save(any(Movimentacao.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void cadastroBloqueiaCompartimentoAntesDeConsultarSaldoEGeraHistorico() {
        when(ingredientes.somarQuantidadePorCompartimento(compartimento.getId())).thenReturn(BigDecimal.ZERO);
        var response = service.cadastrar(new CadastroIngredienteRequest("Farinha", TipoIngrediente.SECO,
                new BigDecimal("400.125"), compartimento.getId(), "Pedro"));

        assertThat(response.quantidade()).isEqualByComparingTo("400.125");
        InOrder ordem = inOrder(compartimentos, ingredientes, movimentacoes);
        ordem.verify(compartimentos).bloquearPorId(compartimento.getId());
        ordem.verify(ingredientes).somarQuantidadePorCompartimento(compartimento.getId());
        ordem.verify(ingredientes).save(any(Ingrediente.class));
        ArgumentCaptor<Movimentacao> captor = ArgumentCaptor.forClass(Movimentacao.class);
        ordem.verify(movimentacoes).save(captor.capture());
        Movimentacao movimento = captor.getValue();
        assertThat(movimento.getOperacao()).isEqualTo(TipoOperacao.ENTRADA);
        assertThat(movimento.getQuantidade()).isEqualByComparingTo("400.125");
        assertThat(movimento.getResponsavel()).isEqualTo("Pedro");
        assertThat(movimento.getData()).isEqualTo(clock.instant());
        assertThat(compartimento.getUltimoTipo()).isEqualTo(TipoIngrediente.SECO);
    }

    @Test
    void cadastroAcimaDaCapacidadeNaoAlteraEstoqueNemHistorico() {
        when(ingredientes.somarQuantidadePorCompartimento(compartimento.getId())).thenReturn(new BigDecimal("500"));
        compartimento.registrarMovimentacao(TipoIngrediente.SECO, clock.instant());
        assertThatThrownBy(() -> service.cadastrar(new CadastroIngredienteRequest("Trigo", TipoIngrediente.SECO,
                new BigDecimal("100.001"), compartimento.getId(), "Pedro")))
                .isInstanceOf(RegraNegocioException.class);
        verify(ingredientes, never()).save(any());
        verifyNoInteractions(movimentacoes);
    }

    @Test
    void retiradaAtualizaSaldoERegistraSaida() {
        UUID id = UUID.randomUUID();
        Ingrediente ingrediente = prepararIngrediente(id);
        var response = service.saida(id, new MovimentacaoRequest(new BigDecimal("150.500"), "Ana"));
        assertThat(ingrediente.getQuantidade()).isEqualByComparingTo("249.500");
        assertThat(response.operacao()).isEqualTo(TipoOperacao.SAIDA);
        assertThat(response.quantidade()).isEqualByComparingTo("150.500");
        assertThat(response.responsavel()).isEqualTo("Ana");
        InOrder ordem = inOrder(ingredientes, compartimentos);
        ordem.verify(ingredientes).buscarCompartimentoId(id);
        ordem.verify(compartimentos).bloquearPorId(compartimento.getId());
        ordem.verify(ingredientes).findById(id);
        verify(movimentacoes).save(any(Movimentacao.class));
    }

    @Test
    void retiradaAcimaDoSaldoNaoGeraHistorico() {
        UUID id = UUID.randomUUID();
        Ingrediente ingrediente = prepararIngrediente(id);
        assertThatThrownBy(() -> service.saida(id, new MovimentacaoRequest(new BigDecimal("400.001"), "Ana")))
                .isInstanceOf(RegraNegocioException.class);
        assertThat(ingrediente.getQuantidade()).isEqualByComparingTo("400");
        verifyNoInteractions(movimentacoes);
    }

    @Test
    void novaEntradaNoMesmoIngredienteRespeitaSaldoTotalDoCompartimento() {
        UUID id = UUID.randomUUID();
        Ingrediente ingrediente = prepararIngrediente(id);
        when(ingredientes.somarQuantidadePorCompartimento(compartimento.getId())).thenReturn(new BigDecimal("550"));
        var response = service.entrada(id, new MovimentacaoRequest(new BigDecimal("50"), "Ana"));
        assertThat(ingrediente.getQuantidade()).isEqualByComparingTo("450");
        assertThat(response.operacao()).isEqualTo(TipoOperacao.ENTRADA);
        verify(movimentacoes).save(any(Movimentacao.class));
    }

    private Ingrediente prepararIngrediente(UUID id) {
        compartimento.registrarMovimentacao(TipoIngrediente.SECO, clock.instant());
        Ingrediente ingrediente = new Ingrediente("Farinha", TipoIngrediente.SECO, new BigDecimal("400"), compartimento);
        when(ingredientes.buscarCompartimentoId(id)).thenReturn(Optional.of(compartimento.getId()));
        when(ingredientes.findById(id)).thenReturn(Optional.of(ingrediente));
        return ingrediente;
    }
}
