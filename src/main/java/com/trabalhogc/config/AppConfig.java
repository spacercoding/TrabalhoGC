package com.trabalhogc.config;

import com.trabalhogc.boundaries.NotificacaoBoundary;
import com.trabalhogc.controllers.ContaBancariaControl;
import com.trabalhogc.controllers.NotificacaoControl;
import com.trabalhogc.controllers.PixControl;
import com.trabalhogc.controllers.RelatorioControl;
import com.trabalhogc.controllers.UsuarioControl;
import com.trabalhogc.reps.ChavePixRepository;
import com.trabalhogc.reps.ChavePixRepositoryImplementation;
import com.trabalhogc.reps.ContaBancariaRepository;
import com.trabalhogc.reps.ContaBancariaRepositoryInMemory;
import com.trabalhogc.reps.TransacaoPixRepository;
import com.trabalhogc.reps.TransacaoPixRepositoryInMemory;
import com.trabalhogc.reps.UsuarioRepository;
import com.trabalhogc.reps.UsuarioRepositoryInMemory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    @ConditionalOnMissingBean
    public UsuarioRepository usuarioRepository() {
        return new UsuarioRepositoryInMemory();
    }

    @Bean
    @ConditionalOnMissingBean
    public ContaBancariaRepository contaBancariaRepository() {
        return new ContaBancariaRepositoryInMemory();
    }

    @Bean
    @ConditionalOnMissingBean
    public ChavePixRepository chavePixRepository() {
        return new ChavePixRepositoryImplementation();
    }

    @Bean
    @ConditionalOnMissingBean
    public TransacaoPixRepository transacaoPixRepository() {
        return new TransacaoPixRepositoryInMemory();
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
    public ContaBancariaControl contaBancariaControl(ContaBancariaRepository contaRepository, UsuarioRepository usuarioRepository) {
        return new ContaBancariaControl(contaRepository, usuarioRepository);
    }

    @Bean
    public PixControl pixControl(ContaBancariaRepository contaRepository, 
                              ChavePixRepository chaveRepository, 
                              TransacaoPixRepository transacaoRepository, 
                              NotificacaoControl notificacaoControl) {
        return new PixControl(contaRepository, chaveRepository, transacaoRepository, notificacaoControl);
    }

    @Bean
    public RelatorioControl relatorioControl(TransacaoPixRepository transacaoRepository) {
        return new RelatorioControl(transacaoRepository);
    }
}
