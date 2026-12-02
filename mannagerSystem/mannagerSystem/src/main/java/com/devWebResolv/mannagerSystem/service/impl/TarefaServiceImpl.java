package com.devWebResolv.mannagerSystem.service.impl;

import com.devWebResolv.mannagerSystem.model.Projeto;
import com.devWebResolv.mannagerSystem.model.StatusTarefa;
import com.devWebResolv.mannagerSystem.model.Tarefa;
import com.devWebResolv.mannagerSystem.repository.ProjetoRepository;
import com.devWebResolv.mannagerSystem.repository.TarefaRepository;
import com.devWebResolv.mannagerSystem.service.TarefaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TarefaServiceImpl implements TarefaService {

    private final TarefaRepository tarefaRepository;
    private final ProjetoRepository projetoRepository;

    public TarefaServiceImpl(TarefaRepository tarefaRepository, ProjetoRepository projetoRepository) {
        this.tarefaRepository = tarefaRepository;
        this.projetoRepository = projetoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Tarefa> listarTodas() {
        return tarefaRepository.findAllWithProjeto();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Tarefa> listarPorProjetoId(Long projetoId) {
        if (projetoId == null) {
            throw new IllegalArgumentException("O ID do projeto não pode ser nulo.");
        }
        return tarefaRepository.findByProjetoIdWithProjeto(projetoId);
    }

    @Override
    @Transactional(readOnly = true)
    public Tarefa buscarPorId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("O ID da tarefa não pode ser nulo.");
        }
        return tarefaRepository.findByIdWithProjeto(id)
                .orElseThrow(() -> new IllegalArgumentException("Tarefa não encontrada com o ID " + id));
    }

    @Override
    @Transactional
    public Tarefa salvar(Tarefa tarefa) {
        if (tarefa == null) {
            throw new IllegalArgumentException("A tarefa não pode ser nula.");
        }

        if (tarefa.getTitulo() == null || tarefa.getTitulo().trim().isEmpty()) {
            throw new IllegalArgumentException("O título da tarefa é obrigatório e não pode ser vazio.");
        }
        tarefa.setTitulo(tarefa.getTitulo().trim());

        if (tarefa.getDescricao() != null) {
            tarefa.setDescricao(tarefa.getDescricao().trim());
        }

        if (tarefa.getProjeto() == null || tarefa.getProjeto().getId() == null) {
            throw new IllegalArgumentException("É obrigatório vincular a tarefa a um projeto existente.");
        }

        Projeto projetoExistente = projetoRepository.findById(tarefa.getProjeto().getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Projeto não encontrado com o ID " + tarefa.getProjeto().getId()));
        tarefa.setProjeto(projetoExistente);

        if (tarefa.getStatus() == null) {
            tarefa.setStatus(StatusTarefa.PENDENTE);
        }

        return tarefaRepository.save(tarefa);
    }

    @Override
    @Transactional
    public Tarefa atualizarStatus(Long id, StatusTarefa status) {
        if (status == null) {
            throw new IllegalArgumentException("O status da tarefa não pode ser nulo.");
        }
        Tarefa tarefa = buscarPorId(id);
        tarefa.setStatus(status);
        return tarefaRepository.save(tarefa);
    }

    @Override
    @Transactional
    public void excluir(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("O ID da tarefa não pode ser nulo.");
        }
        if (!tarefaRepository.existsById(id)) {
            throw new IllegalArgumentException("Tarefa não encontrada com o ID " + id + " para exclusão.");
        }
        tarefaRepository.deleteById(id);
    }
}
