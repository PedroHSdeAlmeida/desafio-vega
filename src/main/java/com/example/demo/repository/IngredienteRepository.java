package com.example.demo.repository;

import com.example.demo.entity.Ingrediente;
import com.example.demo.entity.TipoIngrediente;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IngredienteRepository extends JpaRepository<Ingrediente, UUID> {
    @EntityGraph(attributePaths = "compartimento")
    List<Ingrediente> findAllByOrderByNomeAscIdAsc();

    @Query("select i.compartimento.id from Ingrediente i where i.id = :id")
    Optional<UUID> buscarCompartimentoId(@Param("id") UUID id);

    @Query("select coalesce(sum(i.quantidade), 0) from Ingrediente i where i.compartimento.id = :id")
    BigDecimal somarQuantidadePorCompartimento(@Param("id") UUID id);

    @Query("select i.compartimento.id as compartimentoId, sum(i.quantidade) as quantidade from Ingrediente i group by i.compartimento.id")
    List<SaldoCompartimento> somarPorCompartimento();

    @Query("select i.tipo as tipo, sum(i.quantidade) as quantidade from Ingrediente i group by i.tipo")
    List<SaldoTipo> somarPorTipo();

    interface SaldoCompartimento {
        UUID getCompartimentoId();
        BigDecimal getQuantidade();
    }

    interface SaldoTipo {
        TipoIngrediente getTipo();
        BigDecimal getQuantidade();
    }
}
