import Distributions.ExponentialDist;
import Distributions.TriangularDist;
import java.io.PrintWriter;
import java.io.IOException;
import java.util.Random;
import java.util.Locale;

public class SimpleTester {
    public static void main(String[] args) {
        //vygenerované pomocou AI
        int samples = 3000;
        Random rand = new Random();

        // Inicializácia tvojich distribúcií
        ExponentialDist expDist = new ExponentialDist(50.0, rand);
        TriangularDist triDist = new TriangularDist(20.0, 40.0, 30.0, rand);

        // Generovanie Exponenciálneho rozdelenia
        saveToFile("data_exponential.txt", expDist, samples);

        // Generovanie Trojuholníkového rozdelenia
        saveToFile("data_triangular.txt", triDist, samples);

        System.out.println("Hotovo! Oba súbory boli vytvorené v priečinku projektu.");
    }

    private static void saveToFile(String fileName, Object dist, int samples) {
        try (PrintWriter writer = new PrintWriter(fileName)) {
            for (int i = 0; i < samples; i++) {
                double value = 0;
                if (dist instanceof ExponentialDist) {
                    value = ((ExponentialDist) dist).sample();
                } else if (dist instanceof TriangularDist) {
                    value = ((TriangularDist) dist).sample();
                }
                writer.printf(Locale.US, "%.4f%n", value);
            }
        } catch (IOException e) {
            System.err.println("Chyba pri zápise do " + fileName + ": " + e.getMessage());
        }
    }
}