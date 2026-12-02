package com.devWebResolv.mannagerSystem.service;

import com.devWebResolv.mannagerSystem.model.StatusTarefa;
import com.devWebResolv.mannagerSystem.model.Tarefa;

import java.util.List;

public interface TarefaService {

    List<Tarefa> listarTodas();

    List<Tarefa> listarPorProjetoId(Long projetoId);

    Tarefa buscarPorId(Long id);

    Tarefa salvar(Tarefa tarefa);

    Tarefa atualizarStatus(Long id, StatusTarefa status);

    void excluir(Long id);
}
