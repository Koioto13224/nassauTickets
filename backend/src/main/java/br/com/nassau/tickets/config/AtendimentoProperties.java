package br.com.nassau.tickets.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.LocalTime;

/**
 * Parâmetros das regras de atendimento, lidos do application.properties (prefixo "atendimento").
 */
@ConfigurationProperties(prefix = "atendimento")
public class AtendimentoProperties {

    private String zona = "America/Recife";
    private double taxaNaoComparecimento = 0.05;
    private final Expediente expediente = new Expediente();
    private final Painel painel = new Painel();
    private final Inicial inicial = new Inicial();

    public String getZona() { return zona; }
    public void setZona(String zona) { this.zona = zona; }
    public double getTaxaNaoComparecimento() { return taxaNaoComparecimento; }
    public void setTaxaNaoComparecimento(double taxa) { this.taxaNaoComparecimento = taxa; }
    public Expediente getExpediente() { return expediente; }
    public Painel getPainel() { return painel; }
    public Inicial getInicial() { return inicial; }

    public static class Expediente {
        private LocalTime inicio = LocalTime.of(7, 0);
        private LocalTime fim = LocalTime.of(17, 0);
        private boolean validar = true;
        private String cronEncerramento = "0 0 17 * * *";

        public LocalTime getInicio() { return inicio; }
        public void setInicio(LocalTime inicio) { this.inicio = inicio; }
        public LocalTime getFim() { return fim; }
        public void setFim(LocalTime fim) { this.fim = fim; }
        public boolean isValidar() { return validar; }
        public void setValidar(boolean validar) { this.validar = validar; }
        public String getCronEncerramento() { return cronEncerramento; }
        public void setCronEncerramento(String cron) { this.cronEncerramento = cron; }
    }

    public static class Painel {
        private int quantidade = 5;

        public int getQuantidade() { return quantidade; }
        public void setQuantidade(int quantidade) { this.quantidade = quantidade; }
    }

    public static class Inicial {
        private String gestorNome = "Gestor";
        private String gestorLogin = "admin";
        private String gestorSenha = "admin123";
        private int guiches = 3;

        public String getGestorNome() { return gestorNome; }
        public void setGestorNome(String gestorNome) { this.gestorNome = gestorNome; }
        public String getGestorLogin() { return gestorLogin; }
        public void setGestorLogin(String gestorLogin) { this.gestorLogin = gestorLogin; }
        public String getGestorSenha() { return gestorSenha; }
        public void setGestorSenha(String gestorSenha) { this.gestorSenha = gestorSenha; }
        public int getGuiches() { return guiches; }
        public void setGuiches(int guiches) { this.guiches = guiches; }
    }
}
