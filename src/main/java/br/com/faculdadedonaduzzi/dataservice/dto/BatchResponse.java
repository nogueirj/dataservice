package br.com.faculdadedonaduzzi.dataservice.dto;

// Java 21 Record para ser rápido
public record BatchResponse(String loteId, String status, String fornecedor) {
}
