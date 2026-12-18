package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "movimentacoes")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Movimentacao {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ingrediente_id", nullable = false, updatable = false)
    private Ingrediente ingrediente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "compartimento_id", nullable = false, updatable = false)
    private Compartimento compartimento;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "tipo_ingrediente", nullable = false, updatable = false, length = 20)
    private TipoIngrediente tipoIngrediente;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, updatable = false, length = 10)
    private TipoOperacao operacao;

    @Column(nullable = false, updatable = false, precision = 12, scale = 3)
    private BigDecimal quantidade;

    @Column(nullable = false, updatable = false)
    private Instant data;

    @Column(nullable = false, updatable = false, length = 120)
    private String responsavel;

    public Movimentacao(Ingrediente ingrediente, TipoOperacao operacao, BigDecimal quantidade,
                       Instant data, String responsavel) {
        this.ingrediente = ingrediente;
        this.compartimento = ingrediente.getCompartimento();
        this.tipoIngrediente = ingrediente.getTipo();
        this.operacao = operacao;
        this.quantidade = quantidade;
        this.data = data;
        this.responsavel = responsavel;
    }
}
