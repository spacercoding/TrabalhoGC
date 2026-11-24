package com.trabalhogc.observability;

import io.micrometer.core.instrument.Counter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/** Rotas didáticas que simulam latência, falhas e volume de PIX. */
@RestController
public class ObservabilityController {

    private final Counter pixAmountCounter;

    public ObservabilityController(Counter pixAmountCounter) {
        this.pixAmountCounter = pixAmountCounter;
    }

    @GetMapping("/saldo")
    public ResponseEntity<Map<String, Object>> saldo() throws InterruptedException {
        esperar(10, 50);
        return ResponseEntity.ok(Map.of("saldo", 1250.75, "moeda", "BRL"));
    }

    @GetMapping("/extrato")
    public ResponseEntity<?> extrato() throws InterruptedException {
        esperar(300, 1200);
        if (ThreadLocalRandom.current().nextDouble() < 0.10) {
            return ResponseEntity.status(500).body(Map.of("erro", "Falha simulada no extrato"));
        }
        return ResponseEntity.ok(Map.of("transacoes", 3));
    }

    @PostMapping("/pix")
    public ResponseEntity<?> pix(@RequestBody(required = false) Map<String, Object> body)
            throws InterruptedException {
        esperar(100, 1500);
        if (ThreadLocalRandom.current().nextDouble() < 0.25) {
            return ResponseEntity.status(500).body(Map.of("erro", "Falha simulada no PIX"));
        }

        double valor = 50.0;
        if (body != null && body.get("valor") != null) {
            try {
                valor = Double.parseDouble(body.get("valor").toString());
            } catch (NumberFormatException ignored) {
                return ResponseEntity.badRequest().body(Map.of("erro", "valor inválido"));
            }
        }
        pixAmountCounter.increment(valor);
        return ResponseEntity.ok(Map.of("sucesso", true, "valor", valor, "moeda", "BRL"));
    }

    private void esperar(int minimoMs, int maximoMs) throws InterruptedException {
        int tempo = ThreadLocalRandom.current().nextInt(minimoMs, maximoMs + 1);
        Thread.sleep(tempo);
    }
}
