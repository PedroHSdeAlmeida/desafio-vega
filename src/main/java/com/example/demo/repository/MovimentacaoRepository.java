package com.example.demo.repository;

import com.example.demo.entity.Movimentacao;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MovimentacaoRepository extends JpaRepository<Movimentacao, UUID> {
    @Override
    @EntityGraph(attributePaths = {"ingrediente", "compartimento"})
    List<Movimentacao> findAll(Sort sort);
}
