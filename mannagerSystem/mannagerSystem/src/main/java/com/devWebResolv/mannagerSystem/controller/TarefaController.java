package com.devWebResolv.mannagerSystem.controller;

import com.devWebResolv.mannagerSystem.model.Projeto;
import com.devWebResolv.mannagerSystem.model.StatusTarefa;
import com.devWebResolv.mannagerSystem.model.Tarefa;
import com.devWebResolv.mannagerSystem.service.ProjetoService;
import com.devWebResolv.mannagerSystem.service.TarefaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/tarefas")
public class TarefaController {

    private final TarefaService tarefaService;
    private final ProjetoService projetoService;

    public TarefaController(TarefaService tarefaService, ProjetoService projetoService) {
        this.tarefaService = tarefaService;
        this.projetoService = projetoService;
    }

    @GetMapping
    public String listar(@RequestParam(name = "projetoId", required = false) Long projetoId, Model model) {
        List<Tarefa> tarefas = (projetoId != null)
                ? tarefaService.listarPorProjetoId(projetoId)
                : tarefaService.listarTodas();

        model.addAttribute("tarefas", tarefas);
        model.addAttribute("projetos", projetoService.listarTodos());
        model.addAttribute("projetoSelecionadoId", projetoId);
        model.addAttribute("statusList", StatusTarefa.values());
        return "tarefa/index";
    }

    @GetMapping("/novo")
    public String exibirFormularioCadastro(@RequestParam(name = "projetoId", required = false) Long projetoId,
                                           Model model) {
        Tarefa tarefa = new Tarefa();
        if (projetoId != null) {
            Projeto projeto = new Projeto();
            projeto.setId(projetoId);
            tarefa.setProjeto(projeto);
        }
        model.addAttribute("tarefa", tarefa);
        model.addAttribute("projetos", projetoService.listarTodos());
        model.addAttribute("statusList", StatusTarefa.values());
        return "tarefa/create";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute("tarefa") Tarefa tarefa,
                         RedirectAttributes redirectAttributes,
                         Model model) {
        try {
            tarefaService.salvar(tarefa);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Tarefa salva com sucesso!");
            return "redirect:/tarefas";
        } catch (IllegalArgumentException e) {
            model.addAttribute("mensagemErro", e.getMessage());
            model.addAttribute("tarefa", tarefa);
            model.addAttribute("projetos", projetoService.listarTodos());
            model.addAttribute("statusList", StatusTarefa.values());
            return "tarefa/create";
        }
    }

    @GetMapping("/editar/{id}")
    public String exibirFormularioEdicao(@PathVariable("id") Long id,
                                         Model model,
                                         RedirectAttributes redirectAttributes) {
        try {
            Tarefa tarefa = tarefaService.buscarPorId(id);
            model.addAttribute("tarefa", tarefa);
            model.addAttribute("projetos", projetoService.listarTodos());
            model.addAttribute("statusList", StatusTarefa.values());
            return "tarefa/create";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("mensagemErro", e.getMessage());
            return "redirect:/tarefas";
        }
    }

    @PostMapping("/{id}/status")
    public String atualizarStatus(@PathVariable("id") Long id,
                                  @RequestParam("status") StatusTarefa status,
                                  @RequestParam(name = "projetoId", required = false) Long projetoId,
                                  RedirectAttributes redirectAttributes) {
        try {
            tarefaService.atualizarStatus(id, status);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Status da tarefa atualizado com sucesso!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("mensagemErro", e.getMessage());
        }
        return projetoId != null ? "redirect:/tarefas?projetoId=" + projetoId : "redirect:/tarefas";
    }

    @GetMapping({"/deletar/{id}", "/excluir/{id}"})
    public String excluir(@PathVariable("id") Long id,
                          @RequestParam(name = "projetoId", required = false) Long projetoId,
                          RedirectAttributes redirectAttributes) {
        try {
            tarefaService.excluir(id);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Tarefa excluída com sucesso!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("mensagemErro", e.getMessage());
        }
        return projetoId != null ? "redirect:/tarefas?projetoId=" + projetoId : "redirect:/tarefas";
    }
}
