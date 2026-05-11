package br.com.faculdadedonaduzzi.dataservice.service;

import ai.onnxruntime.*;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;

@Service
public class OnnxModelService {

    private static final Logger logger = LoggerFactory.getLogger(OnnxModelService.class);

    @Value("${modelo.onnx.caminho:scripts/fish_lr_model.onnx}")
    private String caminhoModelo;

    private OrtEnvironment env;
    private OrtSession session;
    private String inputName;
    private String outputLabelName;

    @PostConstruct
    public void init() throws Exception {
        try {
            env = OrtEnvironment.getEnvironment();
            OrtSession.SessionOptions options = new OrtSession.SessionOptions();
            options.setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT);
            
            // Resolver o caminho do modelo de forma robusta
            Path modelPath = Paths.get(caminhoModelo);
            if (!Files.exists(modelPath)) {
                logger.warn("Arquivo do modelo não encontrado em: {}", modelPath.toAbsolutePath());
                throw new RuntimeException("Arquivo do modelo ONNX não encontrado em: " + modelPath.toAbsolutePath());
            }
            
            logger.info("Carregando modelo ONNX de: {}", modelPath.toAbsolutePath());
            byte[] modelBytes = Files.readAllBytes(modelPath);
            session = env.createSession(modelBytes, options);

            // Identificar nome da entrada
            if (session.getInputNames().isEmpty()) {
                throw new RuntimeException("Modelo ONNX não possui entradas");
            }
            inputName = session.getInputNames().iterator().next();
            logger.info("Nome da entrada identificado: {}", inputName);

            // Identificar a saída de rótulo (geralmente "output_label" ou similar)
            if (session.getOutputNames().isEmpty()) {
                throw new RuntimeException("Modelo ONNX não possui saídas");
            }
            
            for (String name : session.getOutputNames()) {
                if (name.toLowerCase().contains("label")) {
                    outputLabelName = name;
                    break;
                }
            }
            
            if (outputLabelName == null) {
                throw new RuntimeException("Não foi encontrada saída de rótulo no modelo ONNX. Saídas disponíveis: " + session.getOutputNames());
            }
            
            logger.info("Nome da saída de rótulo identificado: {}", outputLabelName);
            logger.info("Modelo ONNX carregado com sucesso");
        } catch (Exception e) {
            logger.error("Erro ao inicializar modelo ONNX", e);
            throw new RuntimeException("Falha ao inicializar OnnxModelService: " + e.getMessage(), e);
        }
    }

    /**
     * Realiza a predição para um vetor de características.
     * @param features vetor de características (ex: 19 floats)
     * @return a classe predita (0 = fresco, 1 = estragado)
     * @throws OrtException se houver erro na inferência
     */
    public int predict(float[] features) throws OrtException {
        if (features == null || features.length == 0) {
            throw new IllegalArgumentException("Features não pode ser nula ou vazia");
        }
        
        if (session == null) {
            throw new RuntimeException("Sessão ONNX não foi inicializada");
        }
        
        // Criar tensor de entrada com shape (1, n_features)
        long[] shape = {1, features.length};
        OnnxTensor inputTensor = OnnxTensor.createTensor(env, new float[][]{features});

        try {
            // Executar inferência
            OrtSession.Result result = session.run(Collections.singletonMap(inputName, inputTensor));

            // Obter a saída de rótulo
            OnnxValue outputValue = result.get(Integer.parseInt(outputLabelName));
            if (outputValue instanceof OnnxTensor) {
                OnnxTensor outputTensor = (OnnxTensor) outputValue;
                // O valor pode ser um array (long[], int[]) ou um escalar
                Object value = outputTensor.getValue();
                if (value instanceof Number) {
                    return ((Number) value).intValue();
                } else if (value instanceof long[]) {
                    long[] arr = (long[]) value;
                    return (int) arr[0];
                } else if (value instanceof int[]) {
                    int[] arr = (int[]) value;
                    return arr[0];
                } else if (value instanceof float[]) {
                    float[] arr = (float[]) value;
                    return Math.round(arr[0]);
                } else if (value instanceof double[]) {
                    double[] arr = (double[]) value;
                    return Math.round((float) arr[0]);
                } else {
                    logger.error("Tipo inesperado na saída: {}", value.getClass());
                    throw new OrtException("Tipo inesperado na saída: " + value.getClass());
                }
            } else {
                logger.error("Saída não é um tensor: {}", outputValue.getClass());
                throw new OrtException("Saída não é um tensor: " + outputValue.getClass());
            }
        } finally {
            // Liberar o tensor de entrada
            if (inputTensor != null) {
                inputTensor.close();
            }
        }
    }
}