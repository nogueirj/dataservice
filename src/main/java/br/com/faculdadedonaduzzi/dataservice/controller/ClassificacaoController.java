package br.com.faculdadedonaduzzi.dataservice.controller;

import br.com.faculdadedonaduzzi.dataservice.dto.BatchResponse;
import br.com.faculdadedonaduzzi.dataservice.dto.LoteInfoDTO;
import br.com.faculdadedonaduzzi.dataservice.service.BatchServiceClient;
import br.com.faculdadedonaduzzi.dataservice.util.FeatureExtractor;
import br.com.faculdadedonaduzzi.dataservice.service.OnnxModelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

@RestController
@RequestMapping("/api/peixe")
public class ClassificacaoController {

    // Caminho para o script Python (ajuste conforme necessário)
    private static final String SCRIPT_PATH = "scripts/predict.py";
    // Caminho para o interpretador Python (use "python3" ou caminho absoluto do venv)
    private static final String PYTHON_INTERPRETER = "python3"; // ou "python" no Windows

    private final BatchServiceClient  batchServiceClient;

    public ClassificacaoController(BatchServiceClient batchServiceClient) {
        this.batchServiceClient = batchServiceClient;
    }

    @PostMapping("/classificar-python")
    public ResponseEntity<String> classificar(@RequestParam("imagem") MultipartFile file) {
        Path tempFile = null;
        try {
            // Salvar a imagem recebida em um arquivo temporário
            tempFile = Files.createTempFile("fish_", ".jpg");
            file.transferTo(tempFile.toFile());

            // Comando para executar o script Python
            ProcessBuilder pb = new ProcessBuilder(
                    PYTHON_INTERPRETER,
                    SCRIPT_PATH,
                    tempFile.toString()
            );
            pb.redirectErrorStream(true); // unifica stdout e stderr
            Process process = pb.start();

            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line);
            }

            int exitCode = process.waitFor();

            Files.deleteIfExists(tempFile);

            if (exitCode != 0) {
                return ResponseEntity.status(500).body("Erro no script Python: " + output);
            }

            String result = output.toString().trim();
            if ("FRESCO".equalsIgnoreCase(result) || "ESTRAGADO".equalsIgnoreCase(result)) {
                return ResponseEntity.ok(result);
            } else {
                return ResponseEntity.status(500).body("Resposta inesperada do script: " + result);
            }

        } catch (Exception e) {
            e.printStackTrace();
            // Limpeza em caso de erro
            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (IOException ex) {
                    // ignorar
                }
            }
            return ResponseEntity.status(500).body("Erro interno: " + e.getMessage());
        }
    }

    @PostMapping("/classificar-python-lote")
    public ResponseEntity<String> classificar(@RequestParam("imagem") MultipartFile file, @RequestParam String idLote) {
        BatchResponse lote = batchServiceClient.buscarInformacoesDoLote(idLote);

        if (lote != null && !lote.status().equalsIgnoreCase("ATIVO")) {
            return ResponseEntity.status(400).body("Lote não encontrado");
        }else{
            Path tempFile = null;
            try {
                // Salvar a imagem recebida em um arquivo temporário
                tempFile = Files.createTempFile("fish_", ".jpg");
                file.transferTo(tempFile.toFile());

                // Comando para executar o script Python
                ProcessBuilder pb = new ProcessBuilder(
                        PYTHON_INTERPRETER,
                        SCRIPT_PATH,
                        tempFile.toString()
                );
                pb.redirectErrorStream(true); // unifica stdout e stderr
                Process process = pb.start();

                BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                StringBuilder output = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line);
                }

                int exitCode = process.waitFor();

                Files.deleteIfExists(tempFile);

                if (exitCode != 0) {
                    return ResponseEntity.status(500).body("Erro no script Python: " + output);
                }

                String result = output.toString().trim();
                if ("FRESCO".equalsIgnoreCase(result) || "ESTRAGADO".equalsIgnoreCase(result)) {
                    return ResponseEntity.ok(result);
                } else {
                    return ResponseEntity.status(500).body("Resposta inesperada do script: " + result);
                }

            } catch (Exception e) {
                e.printStackTrace();
                // Limpeza em caso de erro
                if (tempFile != null) {
                    try {
                        Files.deleteIfExists(tempFile);
                    } catch (IOException ex) {
                        // ignorar
                    }
                }
                return ResponseEntity.status(500).body("Erro interno: " + e.getMessage());
            }
        }
    }
}