package com.trabalhogc;

import com.trabalhogc.model.Teste;
import com.trabalhogc.reps.TesteRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TesteController {

    private final TesteRepository repository;

    public TesteController(TesteRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/api/teste-db")
    public String inicio() {

        Teste teste = new Teste("Olá, PostgreSQL!");

        repository.save(teste);

        return "Dados salvos no PostgreSQL!";
    }
}