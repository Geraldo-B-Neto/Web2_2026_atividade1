package com.devWebResolv.mannagerSystem.controller;

import com.devWebResolv.mannagerSystem.config.SecurityConfig;
import com.devWebResolv.mannagerSystem.model.Tecnologia;
import com.devWebResolv.mannagerSystem.repository.ProjetoRepository;
import com.devWebResolv.mannagerSystem.repository.TecnologiaRepository;
import com.devWebResolv.mannagerSystem.service.TecnologiaService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TecnologiaController.class)
@Import(SecurityConfig.class)
class TecnologiaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TecnologiaService tecnologiaService;

    @MockitoBean
    private ProjetoRepository projetoRepository;

    @MockitoBean
    private TecnologiaRepository tecnologiaRepository;

    @Test
    @DisplayName("GET /tecnologias sem autenticação deve redirecionar para /login")
    void deveRedirecionarParaLoginQuandoNaoAutenticado() throws Exception {
        mockMvc.perform(get("/tecnologias"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        verifyNoInteractions(tecnologiaService);
    }

    @Test
    @WithMockUser(roles = "GUEST")
    @DisplayName("GET /tecnologias com role sem permissão deve retornar 403 Forbidden")
    void deveRetornar403QuandoRoleNaoAutorizada() throws Exception {
        mockMvc.perform(get("/tecnologias"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(tecnologiaService);
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /tecnologias autenticado deve listar tecnologias")
    void deveListarTecnologiasQuandoAutenticado() throws Exception {
        when(tecnologiaService.listarTodas()).thenReturn(List.of(new Tecnologia(1L, "Spring Boot", "Backend")));

        mockMvc.perform(get("/tecnologias"))
                .andExpect(status().isOk())
                .andExpect(view().name("tecnologia/index"))
                .andExpect(model().attributeExists("tecnologias"));

        verify(tecnologiaService).listarTodas();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("GET /tecnologias/novo deve exibir formulário de criação")
    void deveExibirFormularioCadastroTecnologia() throws Exception {
        mockMvc.perform(get("/tecnologias/novo"))
                .andExpect(status().isOk())
                .andExpect(view().name("tecnologia/create"))
                .andExpect(model().attributeExists("tecnologia"));
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /tecnologias/editar/{id} deve exibir formulário quando tecnologia existir")
    void deveExibirFormularioEdicaoTecnologia() throws Exception {
        when(tecnologiaService.buscarPorId(1L)).thenReturn(new Tecnologia(1L, "React", "Frontend"));

        mockMvc.perform(get("/tecnologias/editar/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("tecnologia/create"))
                .andExpect(model().attributeExists("tecnologia"));

        verify(tecnologiaService).buscarPorId(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /tecnologias/editar/{id} deve redirecionar com erro se não encontrada")
    void deveRedirecionarQuandoTecnologiaNaoEncontrada() throws Exception {
        when(tecnologiaService.buscarPorId(99L)).thenThrow(new IllegalArgumentException("Tecnologia não encontrada"));

        mockMvc.perform(get("/tecnologias/editar/99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tecnologias"))
                .andExpect(flash().attributeExists("mensagemErro"));

        verify(tecnologiaService).buscarPorId(99L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("POST /tecnologias/salvar válido deve salvar e redirecionar")
    void deveSalvarTecnologiaValida() throws Exception {
        when(tecnologiaService.salvar(any(Tecnologia.class))).thenAnswer(inv -> inv.getArgument(0));

        mockMvc.perform(post("/tecnologias/salvar")
                        .with(csrf())
                        .param("nome", "Docker")
                        .param("categoria", "DevOps"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tecnologias"))
                .andExpect(flash().attributeExists("mensagemSucesso"));

        verify(tecnologiaService).salvar(any(Tecnologia.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("POST /tecnologias/salvar inválido deve retornar erros de validação")
    void deveRetornarErroValidacaoParaNomeCurtoOuVazio() throws Exception {
        mockMvc.perform(post("/tecnologias/salvar")
                        .with(csrf())
                        .param("nome", "A")
                        .param("categoria", "Backend"))
                .andExpect(status().isOk())
                .andExpect(view().name("tecnologia/create"))
                .andExpect(model().attributeHasFieldErrors("tecnologia", "nome"))
                .andExpect(model().attributeExists("mensagemErro"));

        verify(tecnologiaService, never()).salvar(any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("POST /tecnologias/salvar com nome duplicado deve retornar erro no campo nome")
    void deveRetornarErroQuandoNomeDuplicado() throws Exception {
        when(tecnologiaService.salvar(any(Tecnologia.class)))
                .thenThrow(new IllegalArgumentException("Já existe uma tecnologia cadastrada com o nome 'Java'."));

        mockMvc.perform(post("/tecnologias/salvar")
                        .with(csrf())
                        .param("nome", "Java")
                        .param("categoria", "Backend"))
                .andExpect(status().isOk())
                .andExpect(view().name("tecnologia/create"))
                .andExpect(model().attributeHasFieldErrors("tecnologia", "nome"))
                .andExpect(model().attributeExists("mensagemErro"));

        verify(tecnologiaService).salvar(any(Tecnologia.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("GET /tecnologias/excluir/{id} deve excluir quando não vinculada a projetos")
    void deveExcluirTecnologiaComSucesso() throws Exception {
        doNothing().when(tecnologiaService).excluir(1L);

        mockMvc.perform(get("/tecnologias/excluir/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tecnologias"))
                .andExpect(flash().attributeExists("mensagemSucesso"));

        verify(tecnologiaService).excluir(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("GET /tecnologias/excluir/{id} deve tratar erro quando vinculada a projetos")
    void deveTratarErroAoExcluirTecnologiaVinculada() throws Exception {
        doThrow(new IllegalStateException("Não é possível excluir pois está vinculada a projetos."))
                .when(tecnologiaService).excluir(1L);

        mockMvc.perform(get("/tecnologias/excluir/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tecnologias"))
                .andExpect(flash().attributeExists("mensagemErro"));

        verify(tecnologiaService).excluir(1L);
    }
}
