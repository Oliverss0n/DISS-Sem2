

import Distributions.ExponentialDist;
import Distributions.TriangularDist;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Random;

public class Tester {

    //trieda kompletne vygenerovana pomocou AI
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

        // Spočítame výskyty v intervaloch
        for (double d : data) {
            for (int i = 0; i < k; i++) {
                if (d >= edges[i] && d < edges[i+1]) {
                    observed[i]++;
                    break;
                }
            }
        }

        // Hlavička tabuľky pre konzolu
        System.out.println("---------------------------------------------------------------------------");
        System.out.printf("%-3s | %-20s | %-8s | %-8s | %-12s\n", "Bin", "Interval (od - do)", "Obs (O)", "Exp (E)", "(O-E)^2 / E");
        System.out.println("---------------------------------------------------------------------------");

        double chi2 = 0;
        for (int i = 0; i < k; i++) {
            // Výpočet čiastkového Chi-kvadrátu pre tento bin
            double diff = observed[i] - expected[i];
            double partialChi2 = Math.pow(diff, 2) / expected[i];
            chi2 += partialChi2;

            // Formátovanie hranice pre krajší výpis (aby tam nebolo Double.MAX_VALUE)
            String rangeTo = (edges[i+1] > 1000000) ? "inf" : String.format("%.2f", edges[i+1]);
            String range = String.format("[%.2f - %s)", edges[i], rangeTo);

            System.out.printf("%-3d | %-20s | %-8d | %-8.2f | %-12.4f\n",
                    i, range, observed[i], expected[i], partialChi2);
        }

        double criticalValue = 30.14; // Pre 20 binov (df=19) a alfa=0.05
        System.out.println("---------------------------------------------------------------------------");
        System.out.printf("CELKOVY CHI-KVADRAT (suma): %.4f\n", chi2);
        System.out.printf("KRITICKA HODNOTA (tabulkova): %.2f\n", criticalValue);

        if (chi2 < criticalValue) {
            System.out.println("VYSLEDOK: Chi^2 < Krit. hodnota => ZHODA POTVRDENA.");
        } else {
            System.out.println("VYSLEDOK: Chi^2 > Krit. hodnota => ZHODA ZAMIETNUTA.");
        }
    }

    private static double triangularCDF(double x, double a, double b, double c) {
        if (x <= a) return 0;
        if (x <= c) return Math.pow(x - a, 2) / ((b - a) * (c - a));
        if (x < b) return 1 - Math.pow(b - x, 2) / ((b - a) * (b - c));
        return 1;
    }
}