package br.com.faculdadedonaduzzi.dataservice.util;

import org.bytedeco.opencv.opencv_core.Mat;
import static org.bytedeco.opencv.global.opencv_core.*;
import static java.lang.Math.*;

/**
 * Extrai estatísticas da GLCM (Gray-Level Co-occurrence Matrix) para 4 direções
 * e retorna 8 valores: média e desvio padrão de contraste, energia, homogeneidade e correlação.
 */
public class GLCM {

    // Níveis de cinza após quantização (mesmo usado no Python: 32)
    private static final int LEVELS = 32;
    // Distância entre pixels
    private static final int DISTANCE = 1;
    // Ângulos: 0°, 45°, 90°, 135° (em radianos)
    private static final double[] ANGLES = {0, PI / 4, PI / 2, 3 * PI / 4};

    /**
     * Extrai as 8 características GLCM da imagem em tons de cinza.
     * @param gray imagem em tons de cinza (Mat do OpenCV, 8 bits, 1 canal)
     * @return vetor de 8 doubles: [cont_mean, cont_std, energy_mean, energy_std, homo_mean, homo_std, corr_mean, corr_std]
     */
    public static double[] extract(Mat gray) {
        int rows = gray.rows();
        int cols = gray.cols();

        // Quantizar a imagem para níveis reduzidos (0 a LEVELS-1)
        int[][] quantized = new int[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                int val = (int) gray.ptr(i, j).get(0) & 0xFF;
                int q = (int) round(val * LEVELS / 256.0);
                if (q < 0) q = 0;
                if (q >= LEVELS) q = LEVELS - 1;
                quantized[i][j] = q;
            }
        }

        // Para cada ângulo, calcular as 4 propriedades
        double[][] values = new double[4][4]; // [propriedade][angulo]

        for (int a = 0; a < ANGLES.length; a++) {
            double angle = ANGLES[a];
            double[][] glcm = computeGLCM(quantized, rows, cols, DISTANCE, angle, LEVELS);

            values[0][a] = computeContrast(glcm, LEVELS);
            values[1][a] = computeEnergy(glcm, LEVELS);
            values[2][a] = computeHomogeneity(glcm, LEVELS);
            values[3][a] = computeCorrelation(glcm, LEVELS);
        }

        // Calcular média e desvio padrão para cada propriedade
        double[] result = new double[8];
        for (int p = 0; p < 4; p++) {
            double sum = 0, sumSq = 0;
            for (int a = 0; a < 4; a++) {
                sum += values[p][a];
                sumSq += values[p][a] * values[p][a];
            }
            double mean = sum / 4.0;
            double variance = (sumSq / 4.0) - (mean * mean);
            double std = sqrt(max(variance, 0.0));
            result[p * 2] = mean;
            result[p * 2 + 1] = std;
        }
        double[] trimmed = new double[7];
        System.arraycopy(result, 0, trimmed, 0, 7);
        return trimmed;
        //return result;
    }

    /**
     * Calcula a GLCM para um deslocamento (dx, dy) definido pelo ângulo.
     * Retorna uma matriz de probabilidades (soma = 1).
     */
    private static double[][] computeGLCM(int[][] quantized, int rows, int cols,
                                          int distance, double angle, int levels) {
        int dx = (int) round(distance * cos(angle));
        int dy = (int) round(distance * sin(angle));

        int[][] glcmInt = new int[levels][levels];
        int totalPairs = 0;

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                int ni = i + dy;
                int nj = j + dx;
                if (ni >= 0 && ni < rows && nj >= 0 && nj < cols) {
                    int val1 = quantized[i][j];
                    int val2 = quantized[ni][nj];
                    glcmInt[val1][val2]++;
                    totalPairs++;
                }
            }
        }

        // Normalizar para probabilidades
        double[][] glcmProb = new double[levels][levels];
        if (totalPairs > 0) {
            for (int i = 0; i < levels; i++) {
                for (int j = 0; j < levels; j++) {
                    glcmProb[i][j] = (double) glcmInt[i][j] / totalPairs;
                }
            }
        }
        return glcmProb;
    }

    private static double computeContrast(double[][] glcm, int levels) {
        double sum = 0;
        for (int i = 0; i < levels; i++) {
            for (int j = 0; j < levels; j++) {
                sum += glcm[i][j] * (i - j) * (i - j);
            }
        }
        return sum;
    }

    private static double computeEnergy(double[][] glcm, int levels) {
        double sum = 0;
        for (int i = 0; i < levels; i++) {
            for (int j = 0; j < levels; j++) {
                sum += glcm[i][j] * glcm[i][j];
            }
        }
        return sum;
    }

    private static double computeHomogeneity(double[][] glcm, int levels) {
        double sum = 0;
        for (int i = 0; i < levels; i++) {
            for (int j = 0; j < levels; j++) {
                sum += glcm[i][j] / (1.0 + Math.abs(i - j));
            }
        }
        return sum;
    }

    private static double computeCorrelation(double[][] glcm, int levels) {
        // Probabilidades marginais
        double[] px = new double[levels];
        double[] py = new double[levels];
        for (int i = 0; i < levels; i++) {
            for (int j = 0; j < levels; j++) {
                px[i] += glcm[i][j];
                py[j] += glcm[i][j];
            }
        }

        // Médias
        double mean_x = 0, mean_y = 0;
        for (int k = 0; k < levels; k++) {
            mean_x += k * px[k];
            mean_y += k * py[k];
        }

        // Desvios
        double var_x = 0, var_y = 0;
        for (int k = 0; k < levels; k++) {
            var_x += (k - mean_x) * (k - mean_x) * px[k];
            var_y += (k - mean_y) * (k - mean_y) * py[k];
        }
        double std_x = sqrt(var_x);
        double std_y = sqrt(var_y);
        if (std_x == 0 || std_y == 0) return 0;

        // Covariância
        double cov = 0;
        for (int i = 0; i < levels; i++) {
            for (int j = 0; j < levels; j++) {
                cov += (i - mean_x) * (j - mean_y) * glcm[i][j];
            }
        }
        return cov / (std_x * std_y);
    }
}