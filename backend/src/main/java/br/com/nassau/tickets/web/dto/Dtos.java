package br.com.nassau.tickets.web.dto;

import br.com.nassau.tickets.domain.Guiche;
import br.com.nassau.tickets.domain.Perfil;
import br.com.nassau.tickets.domain.Senha;
import br.com.nassau.tickets.domain.StatusSenha;
import br.com.nassau.tickets.domain.TipoSenha;
import br.com.nassau.tickets.domain.Usuario;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

/** DTOs (objetos de entrada e saída da API REST). */
public final class Dtos {

    private Dtos() { }

    // ---------------- Autenticação ----------------

    public record LoginRequest(@NotBlank String login, @NotBlank String senha) { }

    public record LoginResponse(String token, String tipo, Instant expiraEm, UsuarioResponse usuario) { }

    // ---------------- Usuários ----------------

    public record UsuarioRequest(
            @NotBlank @Size(max = 120) String nome,
            @NotBlank @Size(min = 3, max = 60) String login,
            @NotBlank @Size(min = 6, max = 60) String senha,
            @NotNull Perfil perfil) { }

    public record UsuarioUpdateRequest(
            @NotBlank @Size(max = 120) String nome,
            @Size(min = 6, max = 60) String senha,
            @NotNull Perfil perfil,
            Boolean ativo) { }

    public record UsuarioResponse(Long id, String nome, String login, Perfil perfil, boolean ativo) {
        public static UsuarioResponse de(Usuario u) {
            return new UsuarioResponse(u.getId(), u.getNome(), u.getLogin(), u.getPerfil(), u.isAtivo());
        }
    }

    // ---------------- Guichês ----------------

    public record GuicheRequest(@NotNull @Min(1) @Max(999) Integer numero, @Size(max = 80) String descricao,
                                Boolean ativo) { }

    public record GuicheResponse(Long id, Integer numero, String descricao, boolean ativo) {
        public static GuicheResponse de(Guiche g) {
            return new GuicheResponse(g.getId(), g.getNumero(), g.getDescricao(), g.isAtivo());
        }
    }

    // ---------------- Senhas ----------------

    public record EmitirSenhaRequest(@NotNull TipoSenha tipo) { }

    public record SenhaResponse(Long id, String codigo, String numeroCurto, TipoSenha tipo, String tipoDescricao,
                                StatusSenha status, LocalDateTime emitidaEm, LocalDateTime primeiraChamadaEm,
                                LocalDateTime segundaChamadaEm, LocalDateTime inicioAtendimentoEm,
                                LocalDateTime fimAtendimentoEm, Integer guiche, String atendente) {
        public static SenhaResponse de(Senha s) {
            return new SenhaResponse(s.getId(), s.getCodigo(), s.getNumeroCurto(), s.getTipo(),
                    s.getTipo().getDescricao(), s.getStatus(), s.getEmitidaEm(), s.getPrimeiraChamadaEm(),
                    s.getSegundaChamadaEm(), s.getInicioAtendimentoEm(), s.getFimAtendimentoEm(),
                    s.getGuiche() == null ? null : s.getGuiche().getNumero(),
                    s.getAtendente() == null ? null : s.getAtendente().getNome());
        }
    }

    /** Comprovante impresso pelo totem. */
    public record SenhaEmitidaResponse(Long id, String codigo, String numeroCurto, TipoSenha tipo,
                                       String tipoDescricao, LocalDateTime emitidaEm, long aFrenteDoMesmoTipo) { }

    /** Senha na previsão de chamada (posição 1 = próxima). */
    public record SenhaFilaResponse(int posicao, String codigo, String numeroCurto, TipoSenha tipo,
                                    String tipoDescricao, LocalDateTime emitidaEm) { }

    /** Previsão da ordem de chamada, calculada com a regra de prioridade sobre a fila atual. */
    public record ProximasResponse(SenhaFilaResponse proxima, List<SenhaFilaResponse> proximas,
                                   long totalAguardando, LocalDateTime atualizadoEm) { }

    public record FilaResponse(LocalDate data, Map<TipoSenha, Long> aguardandoPorTipo, long totalAguardando) { }

    public record EventoResponse(StatusSenha statusAnterior, StatusSenha statusNovo, LocalDateTime ocorridoEm,
                                 String observacao) { }

    // ---------------- Atendimento ----------------

    public record ChamarProximaRequest(@NotNull Long guicheId) { }

    // ---------------- Painel ----------------

    public record ChamadaPainelResponse(String codigo, String numeroCurto, TipoSenha tipo, String tipoDescricao,
                                        Integer guiche, LocalDateTime chamadaEm, boolean ultimaChamada,
                                        StatusSenha status, String mensagemAudio) { }

    public record PainelResponse(LocalDateTime atualizadoEm, ChamadaPainelResponse atual,
                                 List<ChamadaPainelResponse> ultimasChamadas) { }

    // ---------------- Expediente / status ----------------

    public record ExpedienteResponse(LocalDateTime agora, LocalTime inicio, LocalTime fim, boolean aberto,
                                     boolean validacaoAtiva) { }

    public record EncerramentoResponse(LocalDateTime encerradoEm, int senhasDescartadas) { }

    public record StatusResponse(String api, String banco, LocalDateTime horario) { }

    // ---------------- Simulação ----------------

    public record SimulacaoRequest(LocalDate data, @NotNull @Min(1) @Max(900) Integer quantidade) { }

    public record SimulacaoResponse(LocalDate data, int emitidas, int atendidas, int naoCompareceram,
                                    int descartadas, Map<TipoSenha, Integer> emitidasPorTipo) { }
}
