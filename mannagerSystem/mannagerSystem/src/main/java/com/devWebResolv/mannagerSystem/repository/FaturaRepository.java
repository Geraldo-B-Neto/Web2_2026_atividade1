package com.devWebResolv.mannagerSystem.repository;

import com.devWebResolv.mannagerSystem.model.Fatura;
import com.devWebResolv.mannagerSystem.model.StatusFatura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FaturaRepository extends JpaRepository<Fatura, Long> {

    Optional<Fatura> findByNumeroIgnoreCase(String numero);

    boolean existsByNumeroIgnoreCase(String numero);

    List<Fatura> findByStatus(StatusFatura status);

    List<Fatura> findByProjetoId(Long projetoId);

    List<Fatura> findByProjetoIdAndStatus(Long projetoId, StatusFatura status);

    List<Fatura> findByDataVencimentoBeforeAndStatus(LocalDate data, StatusFatura status);

    @Query("SELECT f FROM Fatura f JOIN FETCH f.projeto")
    List<Fatura> findAllWithProjeto();

    @Query("SELECT f FROM Fatura f JOIN FETCH f.projeto p WHERE p.id = :projetoId")
    List<Fatura> findByProjetoIdWithProjeto(@Param("projetoId") Long projetoId);

    @Query("SELECT f FROM Fatura f JOIN FETCH f.projeto WHERE f.id = :id")
    Optional<Fatura> findByIdWithProjeto(@Param("id") Long id);
}
