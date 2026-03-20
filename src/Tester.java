

import Distributions.ExponentialDist;
import Distributions.TriangularDist;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Random;

public class Tester {

    public static void main(String[] args) {
        int samples = 1000;
        int bins = 20;
        Random rand = new Random();

        System.out.println("=== CHI-SQUARE TEST (n=" + samples + ") ===");

        // Vygenerujeme dáta pre oba testy
        double[] expData = generateExponentialData(samples, 60.0, rand);
        double[] triData = generateTriangularData(samples, 10, 120, 35, rand);

        // 1. Test Exponenciálneho
        testExponential(expData, bins, 60.0);

        System.out.println("\n" + "-".repeat(40) + "\n");

        // 2. Test Trojuholníkového
        testTriangular(triData, bins, 10, 120, 35);

        // EXPORT DO CSV
        exportToCSV(expData, triData, "histogram_data.csv");
    }

    private static double[] generateExponentialData(int n, double mean, Random rand) {
        ExponentialDist dist = new ExponentialDist(mean, rand);
        double[] data = new double[n];
        for (int i = 0; i < n; i++) data[i] = dist.sample();
        return data;
    }

    private static double[] generateTriangularData(int n, double min, double max, double mod, Random rand) {
        TriangularDist dist = new TriangularDist(min, max, mod, rand);
        double[] data = new double[n];
        for (int i = 0; i < n; i++) data[i] = dist.sample();
        return data;
    }

    private static void testExponential(double[] data, int k, double mean) {
        System.out.println("Testujem EXPONENCIALNE (mean=" + mean + ")");
        int n = data.length;
        double[] binsEdges = new double[k + 1];
        for (int i = 0; i <= k; i++) {
            double p = (double) i / k;
            if (i == k) binsEdges[i] = Double.MAX_VALUE;
            else binsEdges[i] = -mean * Math.log(1 - p);
        }
        runTest(data, binsEdges, k, n);
    }

    private static void testTriangular(double[] data, int k, double min, double max, double mod) {
        System.out.println("Testujem TROJUHOLNIKOVE (min=" + min + ", max=" + max + ", mod=" + mod + ")");
        int n = data.length;
        double[] binsEdges = new double[k + 1];
        double step = (max - min) / k;
        for (int i = 0; i <= k; i++) binsEdges[i] = min + i * step;

        double[] expected = new double[k];
        for (int i = 0; i < k; i++) {
            expected[i] = n * (triangularCDF(binsEdges[i+1], min, max, mod) - triangularCDF(binsEdges[i], min, max, mod));
        }
        runTestWithExpected(data, binsEdges, expected, k);
    }

    private static void exportToCSV(double[] col1, double[] col2, String fileName) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            writer.println("Exponential;Triangular"); // Hlavička
            for (int i = 0; i < col1.length; i++) {
                // Používame bodku ako desatinný oddelovač a bodkočiarku ako separátor stĺpcov
                writer.printf("%.4f;%.4f\n", col1[i], col2[i]);
            }
            System.out.println("\n[!] Data boli uspesne exportovane do: " + fileName);
        } catch (IOException e) {
            System.err.println("Chyba pri zapise do CSV: " + e.getMessage());
        }
    }

    // ... (runTest, runTestWithExpected a triangularCDF zostavaju rovnake ako predtym)
    private static void runTest(double[] data, double[] edges, int k, int n) {
        double expectedPerBin = (double) n / k;
        double[] expected = new double[k];
        Arrays.fill(expected, expectedPerBin);
        runTestWithExpected(data, edges, expected, k);
    }

    private static void runTestWithExpected(double[] data, double[] edges, double[] expected, int k) {
        int[] observed = new int[k];
        for (double d : data) {
            for (int i = 0; i < k; i++) {
                if (d >= edges[i] && d < edges[i+1]) {
                    observed[i]++;
                    break;
                }
            }
        }
        double chi2 = 0;
        for (int i = 0; i < k; i++) {
            chi2 += Math.pow(observed[i] - expected[i], 2) / expected[i];
        }
        double criticalValue = 30.14;
        System.out.printf("Vypocitane Chi^2: %.4f\n", chi2);
        if (chi2 < criticalValue) System.out.println("VYSLEDOK: Zhoda potvrdena.");
        else System.out.println("VYSLEDOK: Zhoda zamietnuta.");
    }

    private static double triangularCDF(double x, double a, double b, double c) {
        if (x <= a) return 0;
        if (x <= c) return Math.pow(x - a, 2) / ((b - a) * (c - a));
        if (x < b) return 1 - Math.pow(b - x, 2) / ((b - a) * (b - c));
        return 1;
    }
}