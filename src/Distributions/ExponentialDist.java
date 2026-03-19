package Distributions;

import java.util.Random;

public class ExponentialDist {
    //Vygenerovane pomocou AI
    private Random random;
    private double lambda;

    public ExponentialDist(double lambda) {
        this.random = new Random();
        this.lambda = lambda;
    }

    public double sample() {
        return -Math.log(1 - random.nextDouble()) / lambda;
    }


}