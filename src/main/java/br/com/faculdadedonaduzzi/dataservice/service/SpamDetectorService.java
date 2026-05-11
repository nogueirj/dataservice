package br.com.faculdadedonaduzzi.dataservice.service;

import br.com.faculdadedonaduzzi.dataservice.dto.*;
import org.springframework.stereotype.Service;

@Service
public class SpamDetectorService {

    public SpamCheckResponse analyze(String text) {
        if (text == null) return new SpamCheckResponse("ERRO", 0.0, false);

        String lower = text.toLowerCase();
        double score = 0.0;

        // "Modelo" Heurístico (Simulando pesos de uma IA)
        if (lower.contains("grátis")) score += 0.4;
        if (lower.contains("dinheiro")) score += 0.3;
        if (lower.contains("clique aqui")) score += 0.5;
        if (lower.contains("promoção")) score += 0.2;

        // Normalização (0 a 1)
        score = Math.min(score, 1.0);

        boolean isSpam = score > 0.6;
        return new SpamCheckResponse(
                isSpam ? "SPAM" : "HAM",
                score,
                isSpam
        );
    }
}
