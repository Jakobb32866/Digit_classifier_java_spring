package pjatk.tpo_pro1.Logic;

import org.springframework.stereotype.Component;
import pjatk.tpo_pro1.Model.TrainingSample;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Wielowarstwowa sieć neuronowa (MLP) z algorytmem wstecznej propagacji błędu.
 *
 * Architektura sieci:
 *   Warstwa wejściowa: 100 neuronów (jeden na każdy piksel siatki 10x10)
 *   Pierwsza ukryta: 64 neurony (aktywacja ReLU)
 *   Druga ukryta: 32 neurony (aktywacja ReLU)
 *   Warstwa wyjściowa: 10 neuronów  (jeden na każdą cyfrę 0-9, aktywacja Softmax)
 *
 * Sieć uczy się metodą SGD (stochastic gradient descent) — wagi są aktualizowane
 * po każdej pojedynczej próbce treningowej.
 */
@Component
public class NeuralNetwork {

    private static final int INPUT = 100;
    private static final int H1 = 64;
    private static final int H2 = 32;
    private static final int OUTPUT = 10;

    //Współczynnik uczenia
    private static final double LEARNING_RATE = 0.005;

    //Wagi połączeń między warstwami W[i][j] to waga połączenia neuronu j z poprzedniej warstwy do neuronu i w następnej warstwie
    private double[][] W1, W2, W3;

    //Biasy
    private double[] b1, b2, b3;

    public NeuralNetwork() {
        initWeights();
    }

    /**
     * Inicjalizacja wag metodą He dedykowaną dla funkcji aktywacji ReLU.
     * Wagi losowane z rozkładu normalnego o odchyleniu sqrt(2 / liczba_wejść).
     */
    private void initWeights() {
        Random rng = new Random(1);
        W1 = randomMatrix(H1, INPUT, rng, Math.sqrt(2.0 / INPUT));
        b1 = new double[H1];
        W2 = randomMatrix(H2, H1, rng, Math.sqrt(2.0 / H1));
        b2 = new double[H2];
        W3 = randomMatrix(OUTPUT, H2, rng, Math.sqrt(2.0 / H2));
        b3 = new double[OUTPUT];
    }

    private double[][] randomMatrix(int rows, int cols, Random rng, double std) {
        double[][] matrix = new double[rows][cols];
        for (int i = 0; i < rows; i++)
            for (int j = 0; j < cols; j++)
                matrix[i][j] = rng.nextGaussian() * std;
        return matrix;
    }

    /**
     * Predykcja zwraca tablicę 10 wartości z zakresu (0, 1) — pewność dla każdej cyfry.
     * Suma wszystkich wartości zawsze wynosi 1.0.
     */
    public double[] predict(double[] input) {
        double[] a1  = relu(linearForward(W1, b1, input));
        double[] a2  = relu(linearForward(W2, b2, a1));
        double[] out = softmax(linearForward(W3, b3, a2));

        //Zabezpieczenie przed NaN
        for (double v : out) {
            if (Double.isNaN(v)) {
                initWeights();
                double[] uniform = new double[OUTPUT];
                for (int i = 0; i < OUTPUT; i++) uniform[i] = 0.1;
                return uniform;
            }
        }
        return out;
    }

    /**
     * Trening sieci na podanym zbiorze próbek.
     * Przed każdym treningiem wagi są resetowane

     */
    public void train(List<TrainingSample> samples, int epochs) {
        if (samples.isEmpty()) return;

        initWeights();

        List<TrainingSample> shuffled = new ArrayList<>(samples);
        Random rng = new Random();

        for (int epoch = 0; epoch < epochs; epoch++) {
            Collections.shuffle(shuffled, rng);
            for (TrainingSample sample : shuffled)
                backprop(sample.getPixelArray(), sample.getLabel());
            System.out.println("Epoch " + (epoch + 1) + "/" + epochs);
        }
        System.out.println("Training complete.");
    }

    /**
     * Backpropagation
     *
     * 1. Forward pass
     * 2. Obliczamy błąd na wyjściu (różnica między predykcją a oczekiwaną wartością)
     * 3. Propagujemy błąd wstecz przez warstwy (chain rule)
     * 4. Aktualizujemy wagi w kierunku zmniejszenia błędu
     */
    private void backprop(double[] input, int label) {

        //zapisujemy wartości przed i po aktywacji
        double[] z1  = linearForward(W1, b1, input);
        double[] a1  = relu(z1);
        double[] z2  = linearForward(W2, b2, a1);
        double[] a2  = relu(z2);
        double[] z3  = linearForward(W3, b3, a2);
        double[] out = softmax(z3);

        //Gradient na warstwie wyjściowej: pochodna Softmax + Cross-Entropy
        //upraszcza się do: predykcja - oczekiwana_wartość (one-hot encoding).
        //Przykład: jeśli cyfra to 3, to oczekujemy [0,0,0,1,0,0,0,0,0,0]
        double[] dz3 = new double[OUTPUT];
        for (int i = 0; i < OUTPUT; i++)
            dz3[i] = out[i] - (i == label ? 1.0 : 0.0);

        updateWeights(W3, b3, outerProduct(dz3, a2), dz3);

        //Propagacja gradientu do warstwy H2 przez pochodną ReLU
        double[] dz2 = reluBackward(matVecTranspose(W3, dz3), z2);
        updateWeights(W2, b2, outerProduct(dz2, a1), dz2);

        //Propagacja gradientu do warstwy H1
        double[] dz1 = reluBackward(matVecTranspose(W2, dz2), z1);
        updateWeights(W1, b1, outerProduct(dz1, input), dz1);
    }

    // ========================= Operacje matematyczne =========================

    /**
     * y = W * x + b
     */
    private double[] linearForward(double[][] W, double[] b, double[] x) {
        double[] out = new double[W.length];
        for (int i = 0; i < W.length; i++) {
            out[i] = b[i];
            for (int j = 0; j < x.length; j++)
                out[i] += W[i][j] * x[j];
        }
        return out;
    }

    /**
     * Funkcja aktywacji ReLU: f(x) = max(0, x)
     */
    private double[] relu(double[] x) {
        double[] out = new double[x.length];
        for (int i = 0; i < x.length; i++)
            out[i] = Math.max(0, x[i]);
        return out;
    }

    /**
     * Pochodna ReLU
     */
    private double[] reluBackward(double[] grad, double[] z) {
        double[] out = new double[grad.length];
        for (int i = 0; i < grad.length; i++)
            out[i] = z[i] > 0 ? grad[i] : 0.0;
        return out;
    }

    /**
     * Funkcja Softmax
     */
    private double[] softmax(double[] x) {
        double max = Double.NEGATIVE_INFINITY;
        for (double v : x) if (v > max) max = v;

        double[] out = new double[x.length];
        double sum = 0;
        for (int i = 0; i < x.length; i++) {
            out[i] = Math.exp(x[i] - max);
            sum += out[i];
        }
        for (int i = 0; i < x.length; i++)
            out[i] /= sum;

        return out;
    }

    /**
     * out[i][j] = a[i] * b[j]
     */
    private double[][] outerProduct(double[] a, double[] b) {
        double[][] out = new double[a.length][b.length];
        for (int i = 0; i < a.length; i++)
            for (int j = 0; j < b.length; j++)
                out[i][j] = a[i] * b[j];
        return out;
    }

    /**
     * W^T * v
     */
    private double[] matVecTranspose(double[][] W, double[] v) {
        double[] out = new double[W[0].length];
        for (int j = 0; j < W[0].length; j++)
            for (int i = 0; i < W.length; i++)
                out[j] += W[i][j] * v[i];
        return out;
    }

    /**
     * W = W - lr * dW
     */
    private void updateWeights(double[][] W, double[] b, double[][] dW, double[] db) {
        for (int i = 0; i < W.length; i++) {
            for (int j = 0; j < W[i].length; j++) {
                double grad = Math.max(-1.0, Math.min(1.0, dW[i][j]));
                W[i][j] -= LEARNING_RATE * grad;
            }
            double gradB = Math.max(-1.0, Math.min(1.0, db[i]));
            b[i] -= LEARNING_RATE * gradB;
        }
    }
}