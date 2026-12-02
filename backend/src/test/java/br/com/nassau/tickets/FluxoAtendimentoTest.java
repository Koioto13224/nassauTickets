package br.com.nassau.tickets;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Testes de ponta a ponta contra um PostgreSQL real (embarcado). */
@SpringBootTest(properties = "atendimento.expediente.validar=false")
@AutoConfigureMockMvc
class FluxoAtendimentoTest {

    private static final EmbeddedPostgres PG;

    static {
        try {
            PG = EmbeddedPostgres.builder().start();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    @DynamicPropertySource
    static void banco(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", () -> PG.getJdbcUrl("postgres", "postgres"));
        r.add("spring.datasource.username", () -> "postgres");
        r.add("spring.datasource.password", () -> "postgres");
    }

    @AfterAll
    static void parar() throws IOException {
        PG.close();
    }

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired JdbcTemplate jdbc;

    private String token;

    @BeforeEach
    void limpar() throws Exception {
        jdbc.update("DELETE FROM evento_senha");
        jdbc.update("DELETE FROM senha");
        jdbc.update("DELETE FROM sequencia_diaria");
        jdbc.update("UPDATE controle_fila SET ultimo_tipo_chamado = NULL");
        token = json(mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"login\":\"admin\",\"senha\":\"admin123\"}")).andExpect(status().isOk()).andReturn())
                .get("token").asText();
    }

    @Test
    void emiteSenhaNoPadraoYYMMDD_PPSQ() throws Exception {
        JsonNode s1 = emitir("SG");
        JsonNode s2 = emitir("SG");
        JsonNode s3 = emitir("SP");
        LocalDate hoje = LocalDate.now(java.time.ZoneId.of("America/Recife"));
        String prefixo = String.format("%02d%02d%02d", hoje.getYear() % 100, hoje.getMonthValue(), hoje.getDayOfMonth());
        assertThat(s1.get("codigo").asText()).isEqualTo(prefixo + "-SG001");
        assertThat(s2.get("codigo").asText()).isEqualTo(prefixo + "-SG002");
        assertThat(s3.get("codigo").asText()).isEqualTo(prefixo + "-SP001");
    }

    @Test
    void chamaRespeitandoAlternanciaDePrioridades() throws Exception {
        emitir("SG"); emitir("SG"); emitir("SE"); emitir("SP"); emitir("SP");
        List<String> ordem = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            JsonNode s = chamar(1);
            ordem.add(s.get("tipo").asText());
            atender(s.get("id").asLong());
        }
        // SP -> SE -> SP -> SG -> SG
        assertThat(ordem).containsExactly("SP", "SE", "SP", "SG", "SG");
        mvc.perform(post("/api/atendimentos/chamar-proxima").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("{\"guicheId\":1}")).andExpect(status().isNotFound());
    }

    @Test
    void previsaoDaFilaSegueAMesmaOrdemDaChamada() throws Exception {
        emitir("SG"); emitir("SG"); emitir("SE"); emitir("SP"); emitir("SP");
        JsonNode prev = json(mvc.perform(get("/api/senhas/proximas")).andExpect(status().isOk()).andReturn());
        List<String> previstos = new ArrayList<>();
        previstos.add(prev.get("proxima").get("tipo").asText());
        prev.get("proximas").forEach(s -> previstos.add(s.get("tipo").asText()));
        assertThat(previstos).containsExactly("SP", "SE", "SP", "SG", "SG");
        assertThat(prev.get("totalAguardando").asInt()).isEqualTo(5);

        // A senha chamada de verdade é a mesma que a previsão indicou como próxima
        String previstaCodigo = prev.get("proxima").get("codigo").asText();
        assertThat(chamar(1).get("codigo").asText()).isEqualTo(previstaCodigo);
    }

    @Test
    void ultimaChamadaDeOutroDiaNaoInfluenciaPrimeiraChamadaDeHoje() throws Exception {
        // Ontem a última senha chamada foi uma SP
        jdbc.update("UPDATE controle_fila SET ultimo_tipo_chamado = 'SP', atualizado_em = now() - interval '1 day'");
        emitir("SE");
        emitir("SP");

        JsonNode prev = json(mvc.perform(get("/api/senhas/proximas")).andExpect(status().isOk()).andReturn());
        assertThat(prev.get("proxima").get("tipo").asText()).isEqualTo("SP");
        assertThat(chamar(1).get("tipo").asText()).isEqualTo("SP");
    }

    @Test
    void naoComparecimentoExigeDuasChamadasEPainelMostraUltimaChamada() throws Exception {
        emitir("SG");
        long id = chamar(1).get("id").asLong();
        acao(id, "nao-compareceu").andExpect(status().isConflict());
        acao(id, "chamar-novamente").andExpect(status().isOk());
        acao(id, "chamar-novamente").andExpect(status().isConflict());

        JsonNode painel = json(mvc.perform(get("/api/painel")).andExpect(status().isOk()).andReturn());
        assertThat(painel.get("atual").get("ultimaChamada").asBoolean()).isTrue();
        assertThat(painel.get("atual").get("mensagemAudio").asText()).startsWith("Última chamada.");

        JsonNode senha = json(acao(id, "nao-compareceu").andExpect(status().isOk()).andReturn());
        assertThat(senha.get("status").asText()).isEqualTo("NAO_COMPARECEU");
    }

    @Test
    void guicheOcupadoNaoPodeChamarOutra() throws Exception {
        emitir("SG"); emitir("SG");
        long id = chamar(1).get("id").asLong();
        acao(id, "iniciar").andExpect(status().isOk());
        mvc.perform(post("/api/atendimentos/chamar-proxima").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("{\"guicheId\":1}")).andExpect(status().isConflict());
    }

    @Test
    void chamadasSimultaneasRecebemSenhasDiferentes() throws Exception {
        for (int i = 0; i < 3; i++) emitir("SG");
        ExecutorService pool = Executors.newFixedThreadPool(3);
        List<Callable<String>> tarefas = new ArrayList<>();
        for (int g = 1; g <= 3; g++) {
            int guiche = g;
            tarefas.add(() -> chamar(guiche).get("codigo").asText());
        }
        List<String> codigos = new ArrayList<>();
        for (Future<String> f : pool.invokeAll(tarefas)) codigos.add(f.get());
        pool.shutdown();
        assertThat(new HashSet<>(codigos)).hasSize(3);
    }

    @Test
    void relatorioDiarioEProtecaoDeRotas() throws Exception {
        emitir("SP"); emitir("SG");
        atender(chamar(1).get("id").asLong());
        mvc.perform(get("/api/relatorios/diario")).andExpect(status().isUnauthorized());
        JsonNode rel = json(mvc.perform(get("/api/relatorios/diario").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andReturn());
        assertThat(rel.get("resumo").get("totalEmitidas").asInt()).isEqualTo(2);
        assertThat(rel.get("resumo").get("totalAtendidas").asInt()).isEqualTo(1);
        assertThat(rel.get("auditoria")).hasSize(1);
        JsonNode naoAtendida = rel.get("detalhado").get(1);
        assertThat(naoAtendida.get("dataHoraAtendimento").isNull()).isTrue();
        assertThat(naoAtendida.get("guiche").isNull()).isTrue();
    }

    @Test
    void simulacaoGeraDadosParaRelatorioMensal() throws Exception {
        LocalDate ontem = LocalDate.now(java.time.ZoneId.of("America/Recife")).minusDays(1);
        JsonNode sim = json(mvc.perform(post("/api/simulacao").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"data\":\"" + ontem + "\",\"quantidade\":200}"))
                .andExpect(status().isCreated()).andReturn());
        int total = sim.get("atendidas").asInt() + sim.get("naoCompareceram").asInt() + sim.get("descartadas").asInt();
        assertThat(total).isEqualTo(200);
        JsonNode rel = json(mvc.perform(get("/api/relatorios/diario?data=" + ontem).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andReturn());
        assertThat(rel.get("resumo").get("totalEmitidas").asInt()).isEqualTo(200);
        assertThat(rel.get("resumo").get("tempoMedioAtendimentoMinutos").asDouble()).isPositive();
    }

    // ---------------- auxiliares ----------------

    private JsonNode emitir(String tipo) throws Exception {
        return json(mvc.perform(post("/api/senhas").contentType(MediaType.APPLICATION_JSON)
                .content("{\"tipo\":\"" + tipo + "\"}")).andExpect(status().isCreated()).andReturn());
    }

    private JsonNode chamar(int guicheId) throws Exception {
        return json(mvc.perform(post("/api/atendimentos/chamar-proxima").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("{\"guicheId\":" + guicheId + "}"))
                .andExpect(status().isOk()).andReturn());
    }

    private void atender(long id) throws Exception {
        acao(id, "iniciar").andExpect(status().isOk());
        acao(id, "finalizar").andExpect(status().isOk());
    }

    private org.springframework.test.web.servlet.ResultActions acao(long id, String acao) throws Exception {
        return mvc.perform(post("/api/atendimentos/" + id + "/" + acao).header("Authorization", "Bearer " + token));
    }

    private JsonNode json(MvcResult r) throws Exception {
        return mapper.readTree(r.getResponse().getContentAsByteArray());
    }
}
