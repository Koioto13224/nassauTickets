package br.com.nassau.tickets.service;

import br.com.nassau.tickets.domain.ControleFila;
import br.com.nassau.tickets.domain.Guiche;
import br.com.nassau.tickets.domain.Senha;
import br.com.nassau.tickets.domain.StatusSenha;
import br.com.nassau.tickets.domain.TipoSenha;
import br.com.nassau.tickets.domain.Usuario;
import br.com.nassau.tickets.repository.ControleFilaRepository;
import br.com.nassau.tickets.repository.GuicheRepository;
import br.com.nassau.tickets.repository.SenhaRepository;
import br.com.nassau.tickets.repository.UsuarioRepository;
import br.com.nassau.tickets.security.UsuarioAutenticado;
import br.com.nassau.tickets.web.dto.Dtos.SenhaResponse;
import br.com.nassau.tickets.web.exception.NegocioException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Ações do Agente Atendente no guichê. */
@Service
public class AtendimentoService {

    private final SenhaRepository senhas;
    private final GuicheRepository guiches;
    private final UsuarioRepository usuarios;
    private final ControleFilaRepository controleFila;
    private final HistoricoService historico;
    private final Clock clock;

    public AtendimentoService(SenhaRepository senhas, GuicheRepository guiches, UsuarioRepository usuarios,
                              ControleFilaRepository controleFila, HistoricoService historico, Clock clock) {
        this.senhas = senhas;
        this.guiches = guiches;
        this.usuarios = usuarios;
        this.controleFila = controleFila;
        this.historico = historico;
        this.clock = clock;
    }

    /**
     * Chama a próxima senha para o guichê seguindo a alternância de prioridades.
     * Concorrência: a linha de controle_fila é travada (SELECT ... FOR UPDATE), então dois
     * atendentes que clicam ao mesmo tempo são atendidos um após o outro e recebem senhas diferentes.
     */
    @Transactional
    public SenhaResponse chamarProxima(Long guicheId, UsuarioAutenticado logado) {
        ControleFila controle = controleFila.travar();
        Guiche guiche = guicheAtivo(guicheId);
        Usuario atendente = usuarios.getReferenceById(logado.id());
        LocalDateTime agora = LocalDateTime.now(clock);

        liberarGuiche(guiche, atendente, agora);

        LocalDate hoje = agora.toLocalDate();
        for (TipoSenha tipo : PoliticaPrioridade.ordemDeBusca(controle.ultimoTipoChamadoEm(hoje))) {
            Optional<Senha> candidata = senhas.findFirstByDataReferenciaAndTipoAndStatusOrderBySequenciaAsc(
                    hoje, tipo, StatusSenha.AGUARDANDO);
            if (candidata.isPresent()) {
                Senha senha = candidata.get();
                StatusSenha anterior = senha.chamar(guiche, atendente, agora);
                controle.registrarChamada(tipo, agora);
                historico.registrar(senha, anterior, agora, atendente, guiche, "Primeira chamada");
                return SenhaResponse.de(senha);
            }
        }
        throw NegocioException.naoEncontrado("Não há senhas aguardando na fila.");
    }

    /** "Chamar novamente": segunda e última chamada da senha. */
    @Transactional
    public SenhaResponse chamarNovamente(Long senhaId, UsuarioAutenticado logado) {
        Senha senha = buscar(senhaId);
        if (senha.getStatus() == StatusSenha.CHAMADA_NOVAMENTE) {
            throw NegocioException.conflito("A senha " + senha.getCodigo()
                    + " já foi chamada duas vezes. Inicie o atendimento ou registre o não comparecimento.");
        }
        LocalDateTime agora = LocalDateTime.now(clock);
        StatusSenha anterior = senha.chamarNovamente(agora);
        historico.registrar(senha, anterior, agora, usuarios.getReferenceById(logado.id()), senha.getGuiche(),
                "Última chamada");
        return SenhaResponse.de(senha);
    }

    @Transactional
    public SenhaResponse iniciar(Long senhaId, UsuarioAutenticado logado) {
        Senha senha = buscar(senhaId);
        LocalDateTime agora = LocalDateTime.now(clock);
        Usuario atendente = usuarios.getReferenceById(logado.id());
        StatusSenha anterior = senha.iniciarAtendimento(atendente, agora);
        historico.registrar(senha, anterior, agora, atendente, senha.getGuiche(), "Atendimento iniciado");
        return SenhaResponse.de(senha);
    }

    @Transactional
    public SenhaResponse finalizar(Long senhaId, UsuarioAutenticado logado) {
        Senha senha = buscar(senhaId);
        LocalDateTime agora = LocalDateTime.now(clock);
        StatusSenha anterior = senha.finalizarAtendimento(agora);
        historico.registrar(senha, anterior, agora, usuarios.getReferenceById(logado.id()), senha.getGuiche(),
                "Atendimento finalizado");
        return SenhaResponse.de(senha);
    }

    /** Senha abandonada: o cliente não compareceu após as duas chamadas. */
    @Transactional
    public SenhaResponse naoCompareceu(Long senhaId, UsuarioAutenticado logado) {
        Senha senha = buscar(senhaId);
        if (senha.getStatus() == StatusSenha.CHAMADA) {
            throw NegocioException.conflito("A senha " + senha.getCodigo()
                    + " foi chamada apenas uma vez. Use \"chamar novamente\" antes de registrar o não comparecimento.");
        }
        LocalDateTime agora = LocalDateTime.now(clock);
        StatusSenha anterior = senha.marcarNaoCompareceu(agora);
        historico.registrar(senha, anterior, agora, usuarios.getReferenceById(logado.id()), senha.getGuiche(),
                "Não compareceu após duas chamadas");
        return SenhaResponse.de(senha);
    }

    /** Senha que ocupa o guichê agora (chamada ou em atendimento), se houver. */
    @Transactional(readOnly = true)
    public Optional<SenhaResponse> atual(Long guicheId) {
        return senhas.findByGuicheIdAndStatusIn(guicheId, StatusSenha.ATIVOS_NO_GUICHE).stream()
                .findFirst().map(SenhaResponse::de);
    }

    /**
     * Antes de chamar outra senha, o guichê precisa estar livre:
     * - em atendimento: deve ser finalizado pelo atendente;
     * - chamada uma vez: deve ser chamada novamente (última chamada) ou atendida;
     * - chamada duas vezes: é considerada abandonada (NAO_COMPARECEU) automaticamente.
     */
    private void liberarGuiche(Guiche guiche, Usuario atendente, LocalDateTime agora) {
        List<Senha> ativas = senhas.findByGuicheIdAndStatusIn(guiche.getId(), StatusSenha.ATIVOS_NO_GUICHE);
        for (Senha s : ativas) {
            switch (s.getStatus()) {
                case EM_ATENDIMENTO -> throw NegocioException.conflito("O guichê " + guiche.getNumero()
                        + " está atendendo a senha " + s.getCodigo() + ". Finalize o atendimento antes de chamar outra.");
                case CHAMADA -> throw NegocioException.conflito("A senha " + s.getCodigo()
                        + " foi chamada uma vez no guichê " + guiche.getNumero()
                        + ". Chame novamente ou inicie o atendimento antes de chamar outra.");
                case CHAMADA_NOVAMENTE -> {
                    StatusSenha anterior = s.marcarNaoCompareceu(agora);
                    historico.registrar(s, anterior, agora, atendente, guiche,
                            "Não compareceu após duas chamadas (registrado ao chamar a próxima)");
                }
                default -> { }
            }
        }
    }

    private Guiche guicheAtivo(Long guicheId) {
        Guiche guiche = guiches.findById(guicheId)
                .orElseThrow(() -> NegocioException.naoEncontrado("Guichê " + guicheId + " não encontrado."));
        if (!guiche.isAtivo()) {
            throw NegocioException.invalido("O guichê " + guiche.getNumero() + " está inativo.");
        }
        return guiche;
    }

    private Senha buscar(Long id) {
        return senhas.findById(id)
                .orElseThrow(() -> NegocioException.naoEncontrado("Senha " + id + " não encontrada."));
    }
}
