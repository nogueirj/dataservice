package br.com.faculdadedonaduzzi.dataservice.service;

import br.com.faculdadedonaduzzi.dataservice.dto.PredictionDTO;
import org.springframework.stereotype.Service;
import java.util.Random;

@Service
public class CreditScoreModelService {

    // Simula os "pesos" que uma IA teria aprendido no treinamento
    private static final double PESO_RENDA = 0.05;
    private static final double PESO_DIVIDA = 0.02;
    private static final double BIAS = 300.0; // Ponto de partida

    public PredictionDTO predict(double renda, double divida) {
        // 1. A Lógica Matemática (A "Inferência")
        // Score = (Renda * 0.05) - (Dívida * 0.02) + 300
        double scoreBase = (renda * PESO_RENDA) - (divida * PESO_DIVIDA) + BIAS;

        // 2. Adicionando "Ruído Estocástico"
        // IAs reais não são determinísticas perfeitas. Vamos adicionar uma variação de +/- 20 pontos
        // para que cada requisição pareça única.
        double ruido = (new Random().nextDouble() * 40) - 20;
        double scoreFinal = scoreBase + ruido;

        // 3. Normalização (Clamp) para garantir limites 0-1000
        scoreFinal = Math.max(0, Math.min(1000, scoreFinal));

        // 4. Regra de Classificação (O "Threshold")
        String categoria = "REJEITADO";
        if (scoreFinal > 700) categoria = "EXCELENTE";
        else if (scoreFinal > 500) categoria = "APROVADO";

        return new PredictionDTO(scoreFinal, categoria);
    }
}