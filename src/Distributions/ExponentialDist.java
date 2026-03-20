package Distributions;

import java.util.Random;

public class ExponentialDist {
    //Vygenerovane pomocou AI
    private Random random;
    private double lambda;

    public ExponentialDist(double lambda, Random genSeed) {
        this.random = new Random(genSeed.nextLong());
        this.lambda = lambda;
    }

    public double sample() {
        return -Math.log(1 - random.nextDouble()) / lambda;
    }


}