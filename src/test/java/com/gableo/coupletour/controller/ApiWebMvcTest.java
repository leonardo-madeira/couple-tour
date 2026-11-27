package com.gableo.coupletour.controller;

import com.gableo.coupletour.dto.AuthDTO;
import com.gableo.coupletour.dto.PronomeDTO;
import com.gableo.coupletour.dto.VinculacaoStatusDTO;
import com.gableo.coupletour.exception.ConflitoException;
import com.gableo.coupletour.exception.CredenciaisInvalidasException;
import com.gableo.coupletour.exception.RecursoNaoEncontradoException;
import com.gableo.coupletour.model.Usuario;
import com.gableo.coupletour.service.AuthService;
import com.gableo.coupletour.service.CasalPageService;
import com.gableo.coupletour.service.CatalogoService;
import com.gableo.coupletour.service.FeedService;
import com.gableo.coupletour.service.JwtService;
import com.gableo.coupletour.service.PostagemService;
import com.gableo.coupletour.service.UsuarioService;
import com.gableo.coupletour.service.VinculacaoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest
@Import(JwtService.class)
class ApiWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private AuthService authService;
    @MockitoBean
    private UsuarioService usuarioService;
    @MockitoBean
    private CatalogoService catalogoService;
    @MockitoBean
    private FeedService feedService;
    @MockitoBean
    private VinculacaoService vinculacaoService;
    @MockitoBean
    private PostagemService postagemService;
    @MockitoBean
    private CasalPageService casalPageService;

    private String bearer;

    @BeforeEach
    void setUp() {
        Usuario usuario = new Usuario();
        usuario.setPublicId("user-1");
        usuario.setNome("Leo");
        usuario.setEmail("leo@example.com");
        usuario.setDataNascimento(LocalDate.of(2000, 1, 1));
        usuario.setUniqueToken("AB12");
        bearer = "Bearer " + jwtService.gerarToken(usuario);
    }

    @Test
    void rotaProtegidaSemTokenRetorna401() throws Exception {
        mockMvc.perform(get("/api/feed"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.mensagem").value("Token de autenticação ausente."));
    }

    @Test
    void tokenInvalidoRetorna401() throws Exception {
        mockMvc.perform(get("/api/feed").header("Authorization", "Bearer lixo"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensagem").value("Token inválido ou expirado."));
    }

    @Test
    void pronomesSaoPublicos() throws Exception {
        when(catalogoService.listarPronomes()).thenReturn(List.of(new PronomeDTO(1, "ela", "dela", "Ela/Dela")));

        mockMvc.perform(get("/api/pronomes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].textoExibicao").value("Ela/Dela"));
    }

    @Test
    void loginRetornaToken() throws Exception {
        when(authService.autenticar(any(AuthDTO.class))).thenReturn("jwt");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"leo@example.com\",\"senha\":\"123456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt"))
                .andExpect(jsonPath("$.tipo").value("Bearer"));
    }

    @Test
    void loginComCorpoInvalidoRetorna400ComCampos() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nao-e-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.email").value("E-mail inválido"))
                .andExpect(jsonPath("$.campos.senha").value("Senha é obrigatória"));
    }

    @Test
    void loginComJsonMalformadoRetorna400() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Corpo da requisição ausente ou malformado."));
    }

    @Test
    void loginComCredenciaisErradasRetorna401() throws Exception {
        when(authService.autenticar(any(AuthDTO.class)))
                .thenThrow(new CredenciaisInvalidasException("E-mail ou senha inválidos."));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"leo@example.com\",\"senha\":\"errada\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensagem").value("E-mail ou senha inválidos."));
    }

    @Test
    void vincularComConflitoRetorna409() throws Exception {
        doThrow(new ConflitoException("Você já possui um relacionamento ativo."))
                .when(vinculacaoService).vincular("user-1", "ZZ99");

        mockMvc.perform(post("/api/vinculacao")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tokenParceiro\":\"ZZ99\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("Você já possui um relacionamento ativo."));
    }

    @Test
    void vincularRetorna201ComStatus() throws Exception {
        when(vinculacaoService.getStatus("user-1")).thenReturn(
                new VinculacaoStatusDTO("AB12", true, new VinculacaoStatusDTO.Parceiro("user-2", "Gabi")));

        mockMvc.perform(post("/api/vinculacao")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tokenParceiro\":\"ZZ99\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.vinculado").value(true))
                .andExpect(jsonPath("$.parceiro.nome").value("Gabi"));
    }

    @Test
    void desvincularRetorna204() throws Exception {
        mockMvc.perform(delete("/api/vinculacao").header("Authorization", bearer))
                .andExpect(status().isNoContent());

        verify(vinculacaoService).desvincular("user-1");
    }

    @Test
    void postagemInexistenteRetorna404() throws Exception {
        when(postagemService.carregarParaEdicao("user-1", 42L))
                .thenThrow(new RecursoNaoEncontradoException("Avaliação não encontrada."));

        mockMvc.perform(get("/api/postagens/42").header("Authorization", bearer))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Avaliação não encontrada."));
    }

    @Test
    void pathVariableComTipoErradoRetorna400() throws Exception {
        mockMvc.perform(get("/api/postagens/abc").header("Authorization", bearer))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Valor inválido para o parâmetro 'lugarId'."));
    }

    @Test
    void metodoNaoSuportadoRetorna405() throws Exception {
        mockMvc.perform(delete("/api/feed").header("Authorization", bearer))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    void seguirCasalRetorna204() throws Exception {
        mockMvc.perform(post("/api/casais/user-9/seguidores").header("Authorization", bearer))
                .andExpect(status().isNoContent());

        verify(casalPageService).seguir("user-1", "user-9");
    }
}
