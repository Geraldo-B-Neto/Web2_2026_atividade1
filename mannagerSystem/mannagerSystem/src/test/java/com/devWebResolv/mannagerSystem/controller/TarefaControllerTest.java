package com.devWebResolv.mannagerSystem.controller;

import com.devWebResolv.mannagerSystem.config.SecurityConfig;
import com.devWebResolv.mannagerSystem.model.Projeto;
import com.devWebResolv.mannagerSystem.model.StatusProjeto;
import com.devWebResolv.mannagerSystem.model.StatusTarefa;
import com.devWebResolv.mannagerSystem.model.Tarefa;
import com.devWebResolv.mannagerSystem.repository.ProjetoRepository;
import com.devWebResolv.mannagerSystem.repository.TecnologiaRepository;
import com.devWebResolv.mannagerSystem.service.ProjetoService;
import com.devWebResolv.mannagerSystem.service.TarefaService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TarefaController.class)
@Import(SecurityConfig.class)
class TarefaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TarefaService tarefaService;

    @MockitoBean
    private ProjetoService projetoService;

    @MockitoBean
    private ProjetoRepository projetoRepository;

    @MockitoBean
    private TecnologiaRepository tecnologiaRepository;

    private Projeto criarProjetoExemplo() {
        return new Projeto(1L, "Sistema Web", "Descrição", StatusProjeto.EM_ANDAMENTO, 10000.0, LocalDate.now().plusDays(15));
    }

    @Test
    @DisplayName("GET /tarefas sem autenticação deve redirecionar para /login")
    void deveRedirecionarParaLoginQuandoNaoAutenticado() throws Exception {
        mockMvc.perform(get("/tarefas"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        verifyNoInteractions(tarefaService);
    }

    @Test
    @WithMockUser(roles = "GUEST")
    @DisplayName("GET /tarefas com role sem permissão deve retornar 403 Forbidden")
    void deveRetornar403ParaRoleNaoAutorizada() throws Exception {
        mockMvc.perform(get("/tarefas"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(tarefaService);
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /tarefas autenticado deve listar todas as tarefas")
    void deveListarTodasTarefasQuandoSemFiltro() throws Exception {
        Projeto projeto = criarProjetoExemplo();
        Tarefa tarefa = new Tarefa(1L, "Criar API", "Endpoints REST", StatusTarefa.PENDENTE, LocalDate.now().plusDays(5), projeto);
        when(tarefaService.listarTodas()).thenReturn(List.of(tarefa));
        when(projetoService.listarTodos()).thenReturn(List.of(projeto));

        mockMvc.perform(get("/tarefas"))
                .andExpect(status().isOk())
                .andExpect(view().name("tarefa/index"))
                .andExpect(model().attributeExists("tarefas", "projetos", "statusList"));

        verify(tarefaService).listarTodas();
        verify(projetoService).listarTodos();
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /tarefas?projetoId=1 deve filtrar tarefas pelo projeto")
    void deveListarTarefasFiltradasPorProjeto() throws Exception {
        Projeto projeto = criarProjetoExemplo();
        Tarefa tarefa = new Tarefa(1L, "Criar API", "Endpoints", StatusTarefa.EM_ANDAMENTO, LocalDate.now().plusDays(5), projeto);
        when(tarefaService.listarPorProjetoId(1L)).thenReturn(List.of(tarefa));
        when(projetoService.listarTodos()).thenReturn(List.of(projeto));

        mockMvc.perform(get("/tarefas").param("projetoId", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("tarefa/index"))
                .andExpect(model().attribute("projetoSelecionadoId", 1L));

        verify(tarefaService).listarPorProjetoId(1L);
        verify(tarefaService, never()).listarTodas();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("GET /tarefas/novo deve exibir formulário de cadastro")
    void deveExibirFormularioCadastroTarefa() throws Exception {
        when(projetoService.listarTodos()).thenReturn(List.of(criarProjetoExemplo()));

        mockMvc.perform(get("/tarefas/novo"))
                .andExpect(status().isOk())
                .andExpect(view().name("tarefa/create"))
                .andExpect(model().attributeExists("tarefa", "projetos", "statusList"));

        verify(projetoService).listarTodos();
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /tarefas/editar/{id} deve exibir formulário quando tarefa existir")
    void deveExibirFormularioEdicaoTarefa() throws Exception {
        Projeto projeto = criarProjetoExemplo();
        Tarefa tarefa = new Tarefa(1L, "Configurar Segurança", "Spring Security", StatusTarefa.PENDENTE, LocalDate.now().plusDays(3), projeto);
        when(tarefaService.buscarPorId(1L)).thenReturn(tarefa);
        when(projetoService.listarTodos()).thenReturn(List.of(projeto));

        mockMvc.perform(get("/tarefas/editar/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("tarefa/create"))
                .andExpect(model().attributeExists("tarefa", "projetos", "statusList"));

        verify(tarefaService).buscarPorId(1L);
        verify(projetoService).listarTodos();
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /tarefas/editar/{id} deve redirecionar com erro quando tarefa não existir")
    void deveRedirecionarQuandoTarefaNaoEncontrada() throws Exception {
        when(tarefaService.buscarPorId(99L)).thenThrow(new IllegalArgumentException("Tarefa não encontrada"));

        mockMvc.perform(get("/tarefas/editar/99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tarefas"))
                .andExpect(flash().attributeExists("mensagemErro"));

        verify(tarefaService).buscarPorId(99L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("POST /tarefas/salvar válido deve salvar tarefa vinculada ao projeto")
    void deveSalvarTarefaValida() throws Exception {
        Projeto projeto = criarProjetoExemplo();
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projeto));
        when(tarefaService.salvar(any(Tarefa.class))).thenAnswer(inv -> inv.getArgument(0));

        mockMvc.perform(post("/tarefas/salvar")
                        .with(csrf())
                        .param("titulo", "Implementar Testes")
                        .param("descricao", "Criar testes unitários dos controllers")
                        .param("projeto", "1")
                        .param("status", "PENDENTE")
                        .param("dataEntrega", LocalDate.now().plusDays(7).toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tarefas"))
                .andExpect(flash().attributeExists("mensagemSucesso"));

        verify(tarefaService).salvar(any(Tarefa.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("POST /tarefas/salvar inválido deve retornar erros de validação para título e projeto")
    void deveRetornarErrosDeValidacaoQuandoTarefaInvalida() throws Exception {
        when(projetoService.listarTodos()).thenReturn(List.of(criarProjetoExemplo()));

        mockMvc.perform(post("/tarefas/salvar")
                        .with(csrf())
                        .param("titulo", "")
                        .param("projeto", "")
                        .param("status", "PENDENTE"))
                .andExpect(status().isOk())
                .andExpect(view().name("tarefa/create"))
                .andExpect(model().attributeHasFieldErrors("tarefa", "titulo", "projeto"))
                .andExpect(model().attributeExists("mensagemErro", "projetos", "statusList"));

        verify(tarefaService, never()).salvar(any());
        verify(projetoService).listarTodos();
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("POST /tarefas/{id}/status deve atualizar status da tarefa e redirecionar")
    void deveAtualizarStatusDaTarefa() throws Exception {
        Projeto projeto = criarProjetoExemplo();
        Tarefa atualizada = new Tarefa(1L, "Criar API", "Desc", StatusTarefa.CONCLUIDA, LocalDate.now(), projeto);
        when(tarefaService.atualizarStatus(1L, StatusTarefa.CONCLUIDA)).thenReturn(atualizada);

        mockMvc.perform(post("/tarefas/1/status")
                        .with(csrf())
                        .param("status", "CONCLUIDA")
                        .param("projetoId", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tarefas?projetoId=1"))
                .andExpect(flash().attributeExists("mensagemSucesso"));

        verify(tarefaService).atualizarStatus(1L, StatusTarefa.CONCLUIDA);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("GET /tarefas/excluir/{id} deve excluir tarefa e redirecionar")
    void deveExcluirTarefaComSucesso() throws Exception {
        doNothing().when(tarefaService).excluir(1L);

        mockMvc.perform(get("/tarefas/excluir/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tarefas"))
                .andExpect(flash().attributeExists("mensagemSucesso"));

        verify(tarefaService).excluir(1L);
    }
}
