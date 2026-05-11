package br.com.faculdadedonaduzzi.dataservice.util;

import org.bytedeco.opencv.opencv_core.Mat;
import static java.lang.Math.*;

public class LBP {

    private static final int POINTS = 16;
    private static final int RADIUS = 2;
    private static final int BINS = POINTS + 2; // 18
    private static final int NON_UNIFORM_CODE = POINTS + 1; // 17

    public static double[] extract(Mat gray) {
        int rows = gray.rows();
        int cols = gray.cols();

        if (rows < 2 * RADIUS + 1 || cols < 2 * RADIUS + 1) {
            throw new IllegalArgumentException("Imagem muito pequena");
        }

        int[] histogram = new int[BINS];

        for (int i = RADIUS; i < rows - RADIUS; i++) {
            for (int j = RADIUS; j < cols - RADIUS; j++) {
                int center = (int) gray.ptr(i, j).get(0) & 0xFF;
                int code = 0;

                for (int p = 0; p < POINTS; p++) {
                    double angle = 2 * PI * p / POINTS;
                    int x = j + (int) round(RADIUS * cos(angle));
                    int y = i - (int) round(RADIUS * sin(angle));
                    int pixel = (int) gray.ptr(y, x).get(0) & 0xFF;
                    if (pixel >= center) {
                        code |= 1 << p;
                    }
                }

                int lbpCode = mapToUniform(code);
                histogram[lbpCode]++;
            }
        }

        double[] features = new double[BINS];
        int totalPixels = (rows - 2 * RADIUS) * (cols - 2 * RADIUS);
        if (totalPixels == 0) return features;

        for (int k = 0; k < BINS; k++) {
            features[k] = (double) histogram[k] / totalPixels;
        }
        return features;
    }

    private static int mapToUniform(int code) {
        int bits = (code << 1) | (code >> (POINTS - 1));
        int transitions = 0;
        for (int i = 0; i < POINTS; i++) {
            if (((bits >> i) & 1) != ((bits >> (i + 1)) & 1)) {
                transitions++;
            }
        }
        if (transitions <= 2) {
            return Integer.bitCount(code); // 0 a 16
        } else {
            return NON_UNIFORM_CODE; // 17
        }
    }
}