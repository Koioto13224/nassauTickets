package br.com.nassau.tickets.config;

import br.com.nassau.tickets.domain.Guiche;
import br.com.nassau.tickets.domain.Perfil;
import br.com.nassau.tickets.domain.Usuario;
import br.com.nassau.tickets.repository.GuicheRepository;
import br.com.nassau.tickets.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Cria o usuário gestor e os guichês iniciais quando o banco está vazio.
 */
@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UsuarioRepository usuarios;
    private final GuicheRepository guiches;
    private final PasswordEncoder encoder;
    private final AtendimentoProperties props;

    public DataInitializer(UsuarioRepository usuarios, GuicheRepository guiches,
                           PasswordEncoder encoder, AtendimentoProperties props) {
        this.usuarios = usuarios;
        this.guiches = guiches;
        this.encoder = encoder;
        this.props = props;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        var inicial = props.getInicial();
        if (usuarios.count() == 0) {
            usuarios.save(new Usuario(inicial.getGestorNome(), inicial.getGestorLogin(),
                    encoder.encode(inicial.getGestorSenha()), Perfil.GESTOR));
            log.info("Usuário gestor inicial criado (login: {})", inicial.getGestorLogin());
        }
        if (guiches.count() == 0) {
            for (int i = 1; i <= inicial.getGuiches(); i++) {
                guiches.save(new Guiche(i, "Guichê " + i));
            }
            log.info("{} guichês iniciais criados", inicial.getGuiches());
        }
    }
}
