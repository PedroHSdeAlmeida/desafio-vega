package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "compartimentos")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Compartimento {
    @Id
    @Column(length = 36)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, unique = true, length = 2)
    private NomeCompartimento nome;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "ultimo_tipo", length = 20)
    private TipoIngrediente ultimoTipo;

    @Column(name = "ultima_movimentacao")
    private Instant ultimaMovimentacao;

    public Compartimento(UUID id, NomeCompartimento nome) {
        this.id = id;
        this.nome = nome;
    }

    public void registrarMovimentacao(TipoIngrediente tipo, Instant instante) {
        this.ultimoTipo = tipo;
        this.ultimaMovimentacao = instante;
    }
}
