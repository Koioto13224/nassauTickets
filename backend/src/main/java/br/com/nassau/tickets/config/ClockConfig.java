package br.com.nassau.tickets.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class ClockConfig {

    /** Relógio único do sistema, no fuso do laboratório. */
    @Bean
    public Clock clock(AtendimentoProperties props) {
        return Clock.system(ZoneId.of(props.getZona()));
    }
}
