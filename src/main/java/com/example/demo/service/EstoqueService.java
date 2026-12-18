package com.example.demo.service;

import com.example.demo.dto.*;
import com.example.demo.entity.*;
import com.example.demo.exception.RecursoNaoEncontradoException;
import com.example.demo.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class EstoqueService {
    private final IngredienteRepository ingredientes;
    private final CompartimentoRepository compartimentos;
    private final MovimentacaoRepository movimentacoes;
    private final PoliticaArmazenamento politica;
    private final Clock clock;

    public EstoqueService(IngredienteRepository ingredientes, CompartimentoRepository compartimentos,
                          MovimentacaoRepository movimentacoes, PoliticaArmazenamento politica, Clock clock) {
        this.ingredientes = ingredientes;
        this.compartimentos = compartimentos;
        this.movimentacoes = movimentacoes;
        this.politica = politica;
        this.clock = clock;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public IngredienteResponse cadastrar(CadastroIngredienteRequest request) {
        Compartimento compartimento = bloquearCompartimento(request.compartimentoId());
        Instant agora = clock.instant().truncatedTo(ChronoUnit.MICROS);
        BigDecimal saldo = ingredientes.somarQuantidadePorCompartimento(compartimento.getId());
        politica.validarEntrada(compartimento, request.tipo(), saldo, request.quantidade(), agora);

        Ingrediente ingrediente = ingredientes.save(new Ingrediente(request.nome().trim(), request.tipo(),
                request.quantidade(), compartimento));
        registrar(ingrediente, TipoOperacao.ENTRADA, request.quantidade(), agora, request.responsavel());
        return IngredienteResponse.de(ingrediente);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public MovimentacaoResponse entrada(UUID id, MovimentacaoRequest request) {
        Ingrediente ingrediente = buscarParaMovimentacao(id);
        Instant agora = clock.instant().truncatedTo(ChronoUnit.MICROS);
        Compartimento compartimento = ingrediente.getCompartimento();
        BigDecimal saldo = ingredientes.somarQuantidadePorCompartimento(compartimento.getId());
        politica.validarEntrada(compartimento, ingrediente.getTipo(), saldo, request.quantidade(), agora);

        ingrediente.adicionar(request.quantidade());
        return MovimentacaoResponse.de(registrar(ingrediente, TipoOperacao.ENTRADA,
                request.quantidade(), agora, request.responsavel()));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public MovimentacaoResponse saida(UUID id, MovimentacaoRequest request) {
        Ingrediente ingrediente = buscarParaMovimentacao(id);
        Instant agora = clock.instant().truncatedTo(ChronoUnit.MICROS);
        politica.validarSaida(ingrediente.getQuantidade(), request.quantidade());

        ingrediente.retirar(request.quantidade());
        return MovimentacaoResponse.de(registrar(ingrediente, TipoOperacao.SAIDA,
                request.quantidade(), agora, request.responsavel()));
    }

    public List<IngredienteResponse> listar() {
        return ingredientes.findAllByOrderByNomeAscIdAsc().stream().map(IngredienteResponse::de).toList();
    }

    public IngredienteResponse buscar(UUID id) {
        return IngredienteResponse.de(buscarIngrediente(id));
    }

    public List<VolumeTipoResponse> volume() {
        Map<TipoIngrediente, BigDecimal> saldos = ingredientes.somarPorTipo().stream()
                .collect(Collectors.toMap(IngredienteRepository.SaldoTipo::getTipo,
                        IngredienteRepository.SaldoTipo::getQuantidade));
        return Arrays.stream(TipoIngrediente.values())
                .map(tipo -> new VolumeTipoResponse(tipo, saldos.getOrDefault(tipo, BigDecimal.ZERO.setScale(3)),
                        tipo.getUnidade()))
                .toList();
    }

    private Ingrediente buscarParaMovimentacao(UUID id) {
        // A FK é imutável. Buscá-la sem carregar a entidade evita manter um saldo antigo no contexto JPA.
        UUID compartimentoId = ingredientes.buscarCompartimentoId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ingrediente não encontrado: " + id));
        bloquearCompartimento(compartimentoId);
        return buscarIngrediente(id);
    }

    private Ingrediente buscarIngrediente(UUID id) {
        return ingredientes.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ingrediente não encontrado: " + id));
    }

    private Compartimento bloquearCompartimento(UUID id) {
        return compartimentos.bloquearPorId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Compartimento não encontrado: " + id));
    }

    private Movimentacao registrar(Ingrediente ingrediente, TipoOperacao operacao, BigDecimal quantidade,
                                  Instant agora, String responsavel) {
        ingrediente.getCompartimento().registrarMovimentacao(ingrediente.getTipo(), agora);
        return movimentacoes.save(new Movimentacao(ingrediente, operacao, quantidade, agora, responsavel.trim()));
    }
}
