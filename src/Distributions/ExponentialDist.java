package Distributions;

import java.util.Random;

public class ExponentialDist {
    //Vygenerovane pomocou AI
    private Random random;
    private double mean;


    public ExponentialDist(double mean, Random genSeed) {
        this.random = new Random(genSeed.nextLong());
        this.mean = mean;
    }

    public double sample() {
        return -Math.log(random.nextDouble()) * this.mean;
    }


}