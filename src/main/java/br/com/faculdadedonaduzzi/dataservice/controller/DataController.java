package br.com.faculdadedonaduzzi.dataservice.controller;

import br.com.faculdadedonaduzzi.dataservice.dto.SpamCheckRequest;
import br.com.faculdadedonaduzzi.dataservice.dto.SpamCheckResponse;
import br.com.faculdadedonaduzzi.dataservice.service.SpamDetectorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1")
public class DataController {

    @Autowired
    private SpamDetectorService spamDetectorService;

    @GetMapping("/status")
    public String checkStatus() {
        return "Microsserviço de Dados operando com sucesso!" +
                "\r\nServidor ativo: " + LocalDateTime.now().toString();
    }

    @PostMapping("/classify")
    public SpamCheckResponse classifyMessage(@RequestBody SpamCheckRequest request) {
        return spamDetectorService.analyze(request.messageContent());
    }
}
