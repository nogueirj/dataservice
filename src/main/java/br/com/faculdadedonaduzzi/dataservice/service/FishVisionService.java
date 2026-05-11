package br.com.faculdadedonaduzzi.dataservice.service;

import br.com.faculdadedonaduzzi.dataservice.dto.BatchResponse;
import br.com.faculdadedonaduzzi.dataservice.dto.LoteInfoDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class FishVisionService {

    private final BatchServiceClient batchServiceClient;

    public FishVisionService(BatchServiceClient batchServiceClient) {
        this.batchServiceClient = batchServiceClient;
    }

    public String analyzeFishQuality(MultipartFile file) {
        try {
            // 1. Salva a imagem temporariamente no servidor
            Path tempDir = Files.createTempDirectory("fish_images");
            File tempFile = new File(tempDir.toFile(), file.getOriginalFilename());
            file.transferTo(tempFile);

            // 2. Chama o script Python usando ProcessBuilder
            // IMPORTANTE: O Python e o script predict.py devem estar acessíveis
            ProcessBuilder pb = new ProcessBuilder(
                    "python",
                    "scripts/predict.py", // Caminho onde vocês salvarão o script
                    tempFile.getAbsolutePath()
            );

            pb.redirectErrorStream(true);
            Process process = pb.start();

            // 3. Lê a resposta do Python (O "Print")
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String result = reader.readLine();

            process.waitFor();

            // Limpeza
            tempFile.delete();
            tempDir.toFile().delete();

            return result != null ? result : "ERRO_LEITURA";

        } catch (Exception e) {
            e.printStackTrace();
            return "ERRO_INTERNO: " + e.getMessage();
        }
    }


    public String analyzeFish(MultipartFile file, String loteId) {
        // 1. COMUNICAÇÃO SÍNCRONA: Pergunta ao outro serviço se o lote é válido
        BatchResponse loteInfo = batchServiceClient.buscarInformacoesDoLote(loteId);

        if (!"ATIVO".equals(loteInfo.status())) {
            throw new IllegalArgumentException("Bloqueado: Lote encerrado ou inválido!");
        }

        // 2. Se chegou aqui, o lote é válido. Podemos gastar processamento rodando o Python!
        // ... (código do ProcessBuilder que fizemos aulas atrás) ...

        return "FRESCO";
    }
}