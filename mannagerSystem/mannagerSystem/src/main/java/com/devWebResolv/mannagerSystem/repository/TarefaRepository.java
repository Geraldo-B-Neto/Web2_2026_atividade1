package com.devWebResolv.mannagerSystem.repository;

import com.devWebResolv.mannagerSystem.model.Tarefa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TarefaRepository extends JpaRepository<Tarefa, Long> {

    List<Tarefa> findByProjetoId(Long projetoId);

    @Query("SELECT t FROM Tarefa t JOIN FETCH t.projeto")
    List<Tarefa> findAllWithProjeto();

    @Query("SELECT t FROM Tarefa t JOIN FETCH t.projeto p WHERE p.id = :projetoId")
    List<Tarefa> findByProjetoIdWithProjeto(@Param("projetoId") Long projetoId);

    @Query("SELECT t FROM Tarefa t JOIN FETCH t.projeto WHERE t.id = :id")
    Optional<Tarefa> findByIdWithProjeto(@Param("id") Long id);
}
