package com.devWebResolv.mannagerSystem.controller;

import com.devWebResolv.mannagerSystem.config.SecurityConfig;
import com.devWebResolv.mannagerSystem.model.Projeto;
import com.devWebResolv.mannagerSystem.model.StatusProjeto;
import com.devWebResolv.mannagerSystem.model.Tecnologia;
import com.devWebResolv.mannagerSystem.repository.ProjetoRepository;
import com.devWebResolv.mannagerSystem.repository.TecnologiaRepository;
import com.devWebResolv.mannagerSystem.service.ProjetoService;
import com.devWebResolv.mannagerSystem.service.TecnologiaService;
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

@WebMvcTest(ProjetoController.class)
@Import(SecurityConfig.class)
class ProjetoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjetoService projetoService;

    @MockitoBean
    private TecnologiaService tecnologiaService;

    @MockitoBean
    private ProjetoRepository projetoRepository;

    @MockitoBean
    private TecnologiaRepository tecnologiaRepository;

    @Test
    @DisplayName("GET /projetos sem autenticação deve redirecionar para /login")
    void deveRedirecionarParaLoginQuandoNaoAutenticado() throws Exception {
        mockMvc.perform(get("/projetos"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        verifyNoInteractions(projetoService);
    }

    @Test
    @WithMockUser(roles = "GUEST")
    @DisplayName("GET /projetos com role sem permissão deve retornar 403 Forbidden")
    void deveRetornar403QuandoUsuarioSemPermissao() throws Exception {
        mockMvc.perform(get("/projetos"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(projetoService);
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /projetos autenticado deve listar projetos e retornar 200 OK")
    void deveListarProjetosQuandoAutenticado() throws Exception {
        Projeto projeto = new Projeto(1L, "Sistema ERP", "Descrição ERP", StatusProjeto.EM_ANDAMENTO, 15000.0, LocalDate.now().plusDays(30));
        when(projetoService.listarTodos()).thenReturn(List.of(projeto));

        mockMvc.perform(get("/projetos"))
                .andExpect(status().isOk())
                .andExpect(view().name("projeto/index"))
                .andExpect(model().attributeExists("projetos"));

        verify(projetoService).listarTodos();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("GET /projetos/novo autenticado deve exibir formulário com status e tecnologias")
    void deveExibirFormularioCadastroProjeto() throws Exception {
        when(tecnologiaService.listarTodas()).thenReturn(List.of(new Tecnologia(1L, "Java", "Backend")));

        mockMvc.perform(get("/projetos/novo"))
                .andExpect(status().isOk())
                .andExpect(view().name("projeto/create"))
                .andExpect(model().attributeExists("projeto", "statusList", "todasTecnologias"));

        verify(tecnologiaService).listarTodas();
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /projetos/editar/{id} deve exibir formulário quando projeto existir")
    void deveExibirFormularioEdicaoQuandoProjetoExistir() throws Exception {
        Projeto projeto = new Projeto(1L, "Portal Web", "Desc", StatusProjeto.EM_TESTES, 8000.0, LocalDate.now().plusDays(10));
        when(projetoService.buscarPorId(1L)).thenReturn(Optional.of(projeto));
        when(tecnologiaService.listarTodas()).thenReturn(List.of());

        mockMvc.perform(get("/projetos/editar/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("projeto/create"))
                .andExpect(model().attributeExists("projeto", "statusList", "todasTecnologias"));

        verify(projetoService).buscarPorId(1L);
        verify(tecnologiaService).listarTodas();
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /projetos/editar/{id} deve redirecionar com erro quando projeto não existir")
    void deveRedirecionarQuandoProjetoNaoEncontradoParaEdicao() throws Exception {
        when(projetoService.buscarPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/projetos/editar/99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projetos"))
                .andExpect(flash().attributeExists("mensagemErro"));

        verify(projetoService).buscarPorId(99L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("POST /projetos/salvar válido deve salvar projeto e redirecionar")
    void deveSalvarProjetoValido() throws Exception {
        when(projetoService.salvar(any(Projeto.class))).thenAnswer(inv -> inv.getArgument(0));

        mockMvc.perform(post("/projetos/salvar")
                        .with(csrf())
                        .param("titulo", "Plataforma DevWeb")
                        .param("descricao", "Sistema completo de gestão")
                        .param("status", "EM_ANDAMENTO")
                        .param("orcamento", "12500.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projetos"))
                .andExpect(flash().attributeExists("mensagemSucesso"));

        verify(projetoService).salvar(any(Projeto.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("POST /projetos/salvar sem CSRF deve ser bloqueado com 403")
    void deveBloquearSalvarSemCsrf() throws Exception {
        mockMvc.perform(post("/projetos/salvar")
                        .param("titulo", "Plataforma DevWeb")
                        .param("status", "EM_ANDAMENTO"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(projetoService);
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("POST /projetos/salvar inválido deve retornar à view create com erros de validação")
    void deveRetornarErrosDeValidacaoAoSalvarProjetoInvalido() throws Exception {
        when(tecnologiaService.listarTodas()).thenReturn(List.of());

        mockMvc.perform(post("/projetos/salvar")
                        .with(csrf())
                        .param("titulo", "")
                        .param("status", "EM_ANDAMENTO")
                        .param("orcamento", "-100"))
                .andExpect(status().isOk())
                .andExpect(view().name("projeto/create"))
                .andExpect(model().attributeHasFieldErrors("projeto", "titulo", "orcamento"))
                .andExpect(model().attributeExists("mensagemErro", "statusList", "todasTecnologias"));

        verify(projetoService, never()).salvar(any());
        verify(tecnologiaService).listarTodas();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("GET /projetos/excluir/{id} deve deletar projeto e redirecionar com sucesso")
    void deveExcluirProjetoComSucesso() throws Exception {
        doNothing().when(projetoService).deletar(1L);

        mockMvc.perform(get("/projetos/excluir/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projetos"))
                .andExpect(flash().attributeExists("mensagemSucesso"));

        verify(projetoService).deletar(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("GET /projetos/excluir/{id} deve redirecionar com erro quando serviço lançar exceção")
    void deveTratarErroAoExcluirProjetoInexistente() throws Exception {
        doThrow(new IllegalArgumentException("Projeto não encontrado")).when(projetoService).deletar(99L);

        mockMvc.perform(get("/projetos/excluir/99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projetos"))
                .andExpect(flash().attributeExists("mensagemErro"));

        verify(projetoService).deletar(99L);
    }
}
