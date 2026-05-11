package br.com.faculdadedonaduzzi.dataservice.util;

import br.com.faculdadedonaduzzi.dataservice.util.LBP;
import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_core.Size;
import static org.bytedeco.opencv.global.opencv_imgproc.*;
import static org.bytedeco.opencv.global.opencv_imgcodecs.*;

public class FeatureExtractor {

    private static final Size TAMANHO_PADRAO = new Size(128, 128);

    /**
     * Extrai as características LBP de uma imagem fornecida como array de bytes.
     * @param imageBytes conteúdo da imagem (JPEG, PNG, etc.)
     * @return vetor de 19 floats (normalizado)
     */
    public static float[] extract(byte[] imageBytes) {
        // Decodificar bytes para Mat
        Mat imagem = imdecode(new Mat(imageBytes), IMREAD_COLOR);
        if (imagem.empty()) {
            throw new RuntimeException("Falha ao decodificar a imagem");
        }

        // Converter para tons de cinza e redimensionar
        Mat gray = new Mat();
        cvtColor(imagem, gray, COLOR_BGR2GRAY);
        resize(gray, gray, TAMANHO_PADRAO);
        equalizeHist(gray, gray); // mesmo pré-processamento do Python

        // Extrair LBP
        double[] lbp = LBP.extract(gray);

        // Converter para float[] (ONNX espera float32)
        float[] features = new float[lbp.length];
        for (int i = 0; i < lbp.length; i++) {
            features[i] = (float) lbp[i];
        }
        return features;
    }
}