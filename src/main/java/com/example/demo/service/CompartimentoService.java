package com.example.demo.service;

import com.example.demo.dto.CompartimentoResponse;
import com.example.demo.dto.ConsultaDisponibilidade;
import com.example.demo.entity.Compartimento;
import com.example.demo.entity.TipoIngrediente;
import com.example.demo.exception.RecursoNaoEncontradoException;
import com.example.demo.repository.CompartimentoRepository;
import com.example.demo.repository.IngredienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
public class CompartimentoService {
    private final CompartimentoRepository compartimentos;
    private final IngredienteRepository ingredientes;
    private final PoliticaArmazenamento politica;
    private final Clock clock;

    public CompartimentoService(CompartimentoRepository compartimentos, IngredienteRepository ingredientes,
                                PoliticaArmazenamento politica, Clock clock) {
        this.compartimentos = compartimentos;
        this.ingredientes = ingredientes;
        this.politica = politica;
        this.clock = clock;
    }

    public List<CompartimentoResponse> listar() {
        Instant agora = clock.instant();
        Map<UUID, BigDecimal> saldos = ingredientes.somarPorCompartimento().stream()
                .collect(Collectors.toMap(IngredienteRepository.SaldoCompartimento::getCompartimentoId,
                        IngredienteRepository.SaldoCompartimento::getQuantidade));
        return compartimentos.findAllByOrderByNomeAsc().stream()
                .map(c -> representar(c, saldos.getOrDefault(c.getId(), BigDecimal.ZERO.setScale(3)), agora))
                .toList();
    }

    public CompartimentoResponse buscar(UUID id) {
        Compartimento compartimento = compartimentos.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Compartimento não encontrado: " + id));
        return representar(compartimento, ingredientes.somarQuantidadePorCompartimento(id), clock.instant());
    }

    public List<CompartimentoResponse> disponiveis(ConsultaDisponibilidade consulta) {
        return listar().stream()
                .filter(c -> c.espacoDisponivelPorTipo().get(consulta.tipo()).compareTo(consulta.quantidade()) >= 0)
                .toList();
    }

    public List<CompartimentoResponse> disponiveisParaVenda(TipoIngrediente tipo) {
        return listar().stream().filter(c -> c.tipoAtual() == tipo && c.quantidadeAtual().signum() > 0).toList();
    }

    private CompartimentoResponse representar(Compartimento compartimento, BigDecimal saldo, Instant agora) {
        Map<TipoIngrediente, BigDecimal> espacos = new EnumMap<>(TipoIngrediente.class);
        for (TipoIngrediente tipo : TipoIngrediente.values()) {
            espacos.put(tipo, politica.espacoDisponivel(compartimento, tipo, saldo, agora));
        }
        TipoIngrediente tipoAtual = saldo.signum() > 0 ? compartimento.getUltimoTipo() : null;
        return new CompartimentoResponse(compartimento.getId(), compartimento.getNome(), tipoAtual,
                compartimento.getUltimoTipo(), compartimento.getUltimaMovimentacao(), saldo, espacos);
    }
}
