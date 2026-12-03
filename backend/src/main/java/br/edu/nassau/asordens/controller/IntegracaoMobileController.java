package br.edu.nassau.asordens.controller;

import br.edu.nassau.asordens.dto.AvaliacaoRequestDTO;
import br.edu.nassau.asordens.model.Chamado;
import br.edu.nassau.asordens.model.PrioridadeChamado;
import br.edu.nassau.asordens.model.Perfil;
import br.edu.nassau.asordens.model.StatusChamado;
import br.edu.nassau.asordens.repository.CategoriaRepository;
import br.edu.nassau.asordens.repository.ChamadoRepository;
import br.edu.nassau.asordens.repository.EquipeRepository;
import br.edu.nassau.asordens.repository.UsuarioRepository;
import br.edu.nassau.asordens.service.ChamadoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.List;

@RestController
@RequestMapping("/api/integracoes/mobile")
public class IntegracaoMobileController {
    private final ChamadoRepository chamados;
    private final UsuarioRepository usuarios;
    private final CategoriaRepository categorias;
    private final EquipeRepository equipes;
    private final ChamadoService chamadoService;
    private final PasswordEncoder senhas;
    private final String chave;
    private final String emailContaIntegracao;

    public IntegracaoMobileController(ChamadoRepository chamados, UsuarioRepository usuarios,
                                      CategoriaRepository categorias, EquipeRepository equipes, PasswordEncoder senhas,
                                      ChamadoService chamadoService,
                                      @Value("${integracao.mobile.chave:}") String chave,
                                      @Value("${integracao.mobile.conta.email:}") String emailContaIntegracao) {
        this.chamados = chamados;
        this.usuarios = usuarios;
        this.categorias = categorias;
        this.equipes = equipes;
        this.senhas = senhas;
        this.chamadoService = chamadoService;
        this.chave = chave;
        this.emailContaIntegracao = emailContaIntegracao;
    }

    @GetMapping("/catalogo")
    public Catalogo catalogo(@RequestHeader(value = "X-Integracao-Chave", defaultValue = "") String chaveRecebida) {
        validarChave(chaveRecebida);
        return new Catalogo(
                categorias.findAll().stream().map(c -> new Opcao(c.getId(), c.getNome())).toList(),
                equipes.findAll().stream().filter(e -> Boolean.TRUE.equals(e.getAtivo()))
                        .map(e -> new Opcao(e.getId(), e.getNome())).toList());
    }

    @PostMapping("/login")
    public Conta autenticar(@RequestHeader(value = "X-Integracao-Chave", defaultValue = "") String chaveRecebida,
                            @Valid @RequestBody Credenciais dados) {
        validarChave(chaveRecebida);
        var usuario = usuarios.findByEmail(dados.email())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (usuario.getPerfil() != Perfil.USER) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        if (!Boolean.TRUE.equals(usuario.getAtivo())
                || !senhas.matches(dados.senha(), usuario.getSenha())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return new Conta(usuario.getId(), usuario.getNome());
    }

    private void validarChave(String chaveRecebida) {
        if (chave.isBlank() || !MessageDigest.isEqual(chave.getBytes(StandardCharsets.UTF_8),
                chaveRecebida.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    @GetMapping("/chamados/{id}/mensagens")
    public List<ChamadoService.MensagemMobile> listarMensagens(@PathVariable UUID id,
            @RequestHeader(value = "X-Integracao-Chave", defaultValue = "") String chaveRecebida) {
        validarChave(chaveRecebida);
        return chamadoService.listarMensagensMobile(id);
    }

    @PostMapping("/chamados/{id}/mensagens")
    public ChamadoService.MensagemMobile enviarMensagem(@PathVariable UUID id,
            @RequestHeader(value = "X-Integracao-Chave", defaultValue = "") String chaveRecebida,
            @Valid @RequestBody Mensagem dados) {
        validarChave(chaveRecebida);
        return chamadoService.enviarMensagemMobile(id, dados.texto());
    }

    @PostMapping("/chamados/situacoes")
    public List<ChamadoService.SituacaoMobile> listarSituacoes(
            @RequestHeader(value = "X-Integracao-Chave", defaultValue = "") String chaveRecebida,
            @Valid @RequestBody ConsultaSituacoes dados) {
        validarChave(chaveRecebida);
        return chamadoService.listarSituacoesMobile(dados.ids());
    }

    @PostMapping("/chamados/{id}/avaliacao")
    public ChamadoService.SituacaoMobile avaliar(@PathVariable UUID id,
            @RequestHeader(value = "X-Integracao-Chave", defaultValue = "") String chaveRecebida,
            @Valid @RequestBody AvaliacaoRequestDTO dados) {
        validarChave(chaveRecebida);
        return chamadoService.avaliarChamadoMobile(id, dados);
    }

    @PostMapping("/chamados")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void importar(@RequestHeader(value = "X-Integracao-Chave", defaultValue = "") String chaveRecebida,
                         @Valid @RequestBody ChamadoMobile dados) {
        if (chave.isBlank() || !MessageDigest.isEqual(chave.getBytes(StandardCharsets.UTF_8),
                chaveRecebida.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        if (chamados.existsByIdMobile(dados.id())) {
            return;
        }

        var solicitante = dados.usuarioWebId() == null
                ? usuarios.findByEmail(emailContaIntegracao)
                : usuarios.findById(dados.usuarioWebId()).filter(u -> u.getEmail().equals(dados.emailSolicitante()));
        var contaSolicitante = solicitante.orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Conta solicitante sem cadastro correspondente no web"));
        var candidatas = categorias.findByNomeIgnoreCase(dados.categoria());
        if (candidatas.size() != 1) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Categoria sem correspondência única no web");
        }

        var status = switch (dados.status()) {
            case ABERTO -> StatusChamado.ABERTO;
            case EM_ATENDIMENTO, AGUARDANDO_USUARIO -> StatusChamado.EM_ANDAMENTO;
            case RESOLVIDO -> StatusChamado.RESOLVIDO;
            case FECHADO -> StatusChamado.FECHADO;
        };
        var prioridade = switch (dados.prioridade()) {
            case BAIXA -> PrioridadeChamado.BAIXA;
            case MEDIA -> PrioridadeChamado.MEDIA;
            case ALTA, CRITICA -> PrioridadeChamado.ALTA;
        };

        chamados.save(Chamado.builder()
                .idMobile(dados.id())
                .titulo(dados.titulo())
                .descricao("E-mail informado no mobile: " + dados.emailSolicitante() + "\n\n" + dados.descricao())
                .categoria(candidatas.get(0))
                .equipe(dados.equipeId() == null ? null : equipes.findById(dados.equipeId()).orElse(null))
                .solicitante(contaSolicitante)
                .status(status)
                .prioridade(prioridade)
                .dataAbertura(dados.dataCriacao())
                .atualizadoEm(dados.dataAtualizacao())
                .build());
    }

    public record ChamadoMobile(
            @NotNull UUID id,
            @NotBlank @Size(max = 255) String titulo,
            @NotBlank String descricao,
            @NotBlank String categoria,
            @NotBlank @Email String emailSolicitante,
            @NotNull PrioridadeMobile prioridade,
            @NotNull StatusMobile status,
            @NotNull OffsetDateTime dataCriacao,
            @NotNull OffsetDateTime dataAtualizacao,
            Long equipeId,
            Long usuarioWebId
    ) {}

    public record Opcao(Long id, String nome) {}
    public record Catalogo(List<Opcao> categorias, List<Opcao> equipes) {}
    public record Credenciais(@NotBlank @Email String email, @NotBlank String senha) {}
    public record Conta(Long id, String nome) {}
    public record Mensagem(@NotBlank @Size(max = 2000) String texto) {}
    public record ConsultaSituacoes(@NotEmpty @Size(max = 100) List<@NotNull UUID> ids) {}

    public enum PrioridadeMobile { BAIXA, MEDIA, ALTA, CRITICA }
    public enum StatusMobile { ABERTO, EM_ATENDIMENTO, AGUARDANDO_USUARIO, RESOLVIDO, FECHADO }
}
