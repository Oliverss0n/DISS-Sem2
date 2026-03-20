package Distributions;

import java.util.Random;

public class TriangularDist {

    private Random random;
    private double min;
    private double max;
    private double modus;

    private final double F_mode;

    public TriangularDist(double min, double max, double modus, Random genSeed) {
        this.random = new Random(genSeed.nextLong());
        this.min = min;
        this.max = max;
        this.modus = modus;
        this.F_mode = (modus - min) / (max - min);
    }

    // vygenerovane pomocou AI
    public double sample() {
        double u = random.nextDouble();
        if (u < F_mode) {
            return min + Math.sqrt(u * (max - min) * (modus - min));
        } else {
            return max - Math.sqrt((1 - u) * (max - min) * (max - modus));
        }
    }

}
