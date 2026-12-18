package com.example.demo.repository;

import com.example.demo.entity.Compartimento;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CompartimentoRepository extends JpaRepository<Compartimento, UUID> {
    List<Compartimento> findAllByOrderByNomeAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Compartimento c where c.id = :id")
    Optional<Compartimento> bloquearPorId(@Param("id") UUID id);
}
