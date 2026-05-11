package br.com.faculdadedonaduzzi.dataservice.service;

import br.com.faculdadedonaduzzi.dataservice.dto.BatchResponse;
import br.com.faculdadedonaduzzi.dataservice.dto.LoteInfoDTO;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class BatchServiceClient {

    private final RestClient restClient;

    // Construtor: Iniciamos o "telefone" apontando para o endereço do Serviço B
    public BatchServiceClient() {
        this.restClient = RestClient.builder()
                .baseUrl("http://localhost:8081/api/lotes")
                .build();
    }

    public BatchResponse buscarInformacoesDoLote(String loteId) {
        // Fazendo a requisição GET síncrona
        return restClient.get()
                .uri("/{id}", loteId)
                .retrieve()
                .body(BatchResponse.class); // Converte o JSON de volta para Java (DTO) automaticamente!
    }
}