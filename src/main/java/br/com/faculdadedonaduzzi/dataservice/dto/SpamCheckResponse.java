package br.com.faculdadedonaduzzi.dataservice.dto;

public record SpamCheckResponse (String category, Double confidenceScore, boolean isBlocked){
}
