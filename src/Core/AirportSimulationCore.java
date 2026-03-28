package Core;

import Distributions.ContinuousUniformDist;
import Distributions.DiscreteEmpiricDist;
import Distributions.ExponentialDist;
import Distributions.TriangularDist;
import Event.Customer;

import java.util.LinkedList;
import java.util.Random;

public class AirportSimulationCore extends EventCore{

    private Random genSeed;
    private ExponentialDist arrivalGen;
    private TriangularDist personalCheckGen;
    protected LinkedList<Customer> customers;
    private DiscreteEmpiricDist boxGen;
    private ContinuousUniformDist xrayGen;
    private ContinuousUniformDist metalGen;
    private Random personalCheckBool;


    public AirportSimulationCore(double max) {
        super(max);
    }

    @Override
    protected void beforeSimulation() {
        this.genSeed = new Random();
        this.arrivalGen = new ExponentialDist(50, genSeed);
        this.personalCheckGen = new TriangularDist(10, 120, 35, genSeed);

        double[] probabilities = {0.15, 0.68, 0.17};
        int[] values = {0, 1, 2};
        this.boxGen = new DiscreteEmpiricDist(probabilities,values,values, genSeed);

        this.metalGen= new ContinuousUniformDist(6,27, genSeed);
        this.xrayGen = new ContinuousUniformDist(9, 46, genSeed);
        this.personalCheckBool = new Random(genSeed.nextLong());


        this.customers = new LinkedList<>();

    }

    @Override
    protected void beforeReplication() {

    }

    @Override
    protected void afterReplication() {

    }

    @Override
    protected void afterSimulation() {

    }


    public int getQueueSize() {
        return 0;
    }

    public ExponentialDist getArrivalGen() {
        return arrivalGen;
    }

}
