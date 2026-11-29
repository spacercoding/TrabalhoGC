package com.trabalhogc.config;

import com.trabalhogc.boundaries.NotificacaoBoundary;
import com.trabalhogc.controllers.ContaBancariaControl;
import com.trabalhogc.controllers.HistoricoAtividadeControl;
import com.trabalhogc.controllers.NotificacaoControl;
import com.trabalhogc.controllers.PixControl;
import com.trabalhogc.controllers.RelatorioControl;
import com.trabalhogc.controllers.UsuarioControl;
import com.trabalhogc.reps.ChavePixRepository;
import com.trabalhogc.reps.ChavePixRepositoryImplementation;
import com.trabalhogc.reps.ContaBancariaRepository;
import com.trabalhogc.reps.ContaBancariaRepositoryInMemory;
import com.trabalhogc.reps.ContatoRepository;
import com.trabalhogc.reps.TransacaoPixRepository;
import com.trabalhogc.reps.TransacaoPixRepositoryInMemory;
import com.trabalhogc.reps.UsuarioRepository;
import com.trabalhogc.reps.UsuarioRepositoryInMemory;
import com.trabalhogc.reps.jpa.ChavePixJpaRepository;
import com.trabalhogc.reps.jpa.ChavePixRepositoryJpaImpl;
import com.trabalhogc.reps.jpa.ContaBancariaJpaRepository;
import com.trabalhogc.reps.jpa.ContaBancariaRepositoryJpaImpl;
import com.trabalhogc.reps.jpa.HistoricoAtividadeJpaRepository;
import com.trabalhogc.reps.jpa.TransacaoPixJpaRepository;
import com.trabalhogc.reps.jpa.TransacaoPixRepositoryJpaImpl;
import com.trabalhogc.reps.jpa.UsuarioJpaRepository;
import com.trabalhogc.reps.jpa.UsuarioRepositoryJpaImpl;
import io.micrometer.core.instrument.Counter;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import com.trabalhogc.controllers.ContatoControl;
import com.trabalhogc.reps.jpa.ContatoJpaRepository;
import com.trabalhogc.reps.jpa.ContatoRepositoryJpaImpl;

@Configuration
public class AppConfig {

    @Bean
    @Primary
    public UsuarioRepository usuarioRepository(UsuarioJpaRepository jpa) {
        return new UsuarioRepositoryJpaImpl(jpa);
    }

    @Bean
    @Primary
    public ContaBancariaRepository contaBancariaRepository(ContaBancariaJpaRepository jpa) {
        return new ContaBancariaRepositoryJpaImpl(jpa);
    }

    @Bean
    @Primary
    public ChavePixRepository chavePixRepository(ChavePixJpaRepository jpa) {
        return new ChavePixRepositoryJpaImpl(jpa);
    }

    @Bean
    @Primary
    public TransacaoPixRepository transacaoPixRepository(TransacaoPixJpaRepository jpa) {
        return new TransacaoPixRepositoryJpaImpl(jpa);
    }

    @Bean
    public NotificacaoBoundary notificacaoBoundary() {
        return new NotificacaoBoundary();
    }

    @Bean
    public NotificacaoControl notificacaoControl(NotificacaoBoundary notificacaoBoundary) {
        return new NotificacaoControl(notificacaoBoundary);
    }

    @Bean
    public UsuarioControl usuarioControl(UsuarioRepository usuarioRepository) {
        return new UsuarioControl(usuarioRepository);
    }

    @Bean
    public HistoricoAtividadeControl historicoAtividadeControl(HistoricoAtividadeJpaRepository repository) {
        return new HistoricoAtividadeControl(repository);
    }

    @Bean
    public ContaBancariaControl contaBancariaControl(ContaBancariaRepository contaRepository,
            UsuarioRepository usuarioRepository) {
        return new ContaBancariaControl(contaRepository, usuarioRepository);
    }

    @Bean
    public PixControl pixControl(ContaBancariaRepository contaRepository,
            ChavePixRepository chaveRepository,
            TransacaoPixRepository transacaoRepository,
            NotificacaoControl notificacaoControl,
            ObjectProvider<Counter> pixAmountCounterProvider) {
        PixControl control = new PixControl(contaRepository, chaveRepository, transacaoRepository, notificacaoControl);
        control.setPixAmountCounter(pixAmountCounterProvider.getIfAvailable());
        return control;
    }

    @Bean
    @Primary
    public ContatoRepository contatoRepository(ContatoJpaRepository jpa) {
        return new ContatoRepositoryJpaImpl(jpa);
    }

    @Bean
    public ContatoControl contatoControl(ContatoRepository contatoRepository, UsuarioRepository usuarioRepository) {
        return new ContatoControl(contatoRepository, usuarioRepository);
    }

    @Bean
    public RelatorioControl relatorioControl(TransacaoPixRepository transacaoRepository) {
        return new RelatorioControl(transacaoRepository);
    }
}
