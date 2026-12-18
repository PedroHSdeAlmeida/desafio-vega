package com.example.demo.service;

import com.example.demo.entity.Compartimento;
import com.example.demo.entity.TipoIngrediente;
import com.example.demo.exception.RegraNegocioException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;

@Component
public class PoliticaArmazenamento {
    private final Clock clock;

    public PoliticaArmazenamento(Clock clock) {
        this.clock = clock;
    }

    public boolean aceitaTipo(Compartimento compartimento, TipoIngrediente tipo, BigDecimal saldo, Instant agora) {
        TipoIngrediente ultimoTipo = compartimento.getUltimoTipo();
        if (ultimoTipo == null || ultimoTipo == tipo) {
            return true;
        }
        if (saldo.signum() > 0) {
            return false;
        }

        LocalDate ultimaData = LocalDate.ofInstant(compartimento.getUltimaMovimentacao(), clock.getZone());
        LocalDate hoje = LocalDate.ofInstant(agora, clock.getZone());
        return ultimaData.isBefore(hoje);
    }

    public BigDecimal espacoDisponivel(Compartimento compartimento, TipoIngrediente tipo,
                                      BigDecimal saldo, Instant agora) {
        if (!aceitaTipo(compartimento, tipo, saldo, agora)) {
            return BigDecimal.ZERO.setScale(3);
        }
        return tipo.getCapacidade().subtract(saldo);
    }

    public void validarEntrada(Compartimento compartimento, TipoIngrediente tipo,
                               BigDecimal saldo, BigDecimal quantidade, Instant agora) {
        if (!aceitaTipo(compartimento, tipo, saldo, agora)) {
            throw new RegraNegocioException("O compartimento " + compartimento.getNome()
                    + " está reservado ao tipo " + compartimento.getUltimoTipo()
                    + ". A troca exige estoque vazio e um novo dia.");
        }

        BigDecimal disponivel = tipo.getCapacidade().subtract(saldo);
        if (quantidade.compareTo(disponivel) > 0) {
            throw new RegraNegocioException("Capacidade insuficiente no compartimento " + compartimento.getNome()
                    + ". Espaço disponível: " + disponivel.toPlainString() + " " + tipo.getUnidade() + ".");
        }
    }

    public void validarSaida(BigDecimal saldo, BigDecimal quantidade) {
        if (quantidade.compareTo(saldo) > 0) {
            throw new RegraNegocioException("Quantidade solicitada excede o saldo do ingrediente: "
                    + saldo.toPlainString() + ".");
        }
    }
}
