package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "ingredientes")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Ingrediente {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36)
    private UUID id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private TipoIngrediente tipo;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal quantidade;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "compartimento_id", nullable = false, updatable = false)
    private Compartimento compartimento;

    public Ingrediente(String nome, TipoIngrediente tipo, BigDecimal quantidade, Compartimento compartimento) {
        this.nome = nome;
        this.tipo = tipo;
        this.quantidade = quantidade;
        this.compartimento = compartimento;
    }

    public void adicionar(BigDecimal quantidade) {
        this.quantidade = this.quantidade.add(quantidade);
    }

    public void retirar(BigDecimal quantidade) {
        this.quantidade = this.quantidade.subtract(quantidade);
    }
}
