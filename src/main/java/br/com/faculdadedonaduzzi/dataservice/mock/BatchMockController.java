package br.com.faculdadedonaduzzi.dataservice.mock;

import br.com.faculdadedonaduzzi.dataservice.dto.BatchResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/lotes")
public class BatchMockController {

    // Simula a resposta do microsserviço de Lotes
    @GetMapping("/{loteId}")
    public BatchResponse validarLote(@PathVariable String loteId) {
        // Se for o lote 990, diz que está ativo. Se não, diz que é inválido.
        if ("990".equals(loteId)) {
            return new BatchResponse(loteId, "ATIVO", "Fornecedor Litoral Sul");
        } else {
            return new BatchResponse(loteId, "ENCERRADO", "Desconhecido");
        }
    }
}

