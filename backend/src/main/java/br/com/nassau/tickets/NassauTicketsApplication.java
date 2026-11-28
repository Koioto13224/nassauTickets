package br.com.nassau.tickets;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

// A autenticação é feita via JWT (JwtAuthenticationFilter); o usuário em memória padrão não é usado.
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
@EnableScheduling
@ConfigurationPropertiesScan
public class NassauTicketsApplication {

    public static void main(String[] args) {
        SpringApplication.run(NassauTicketsApplication.class, args);
    }
}
