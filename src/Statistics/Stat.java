package Statistics;

public class Stat {

    //interval spolahlivosti zatial netreba

    private double sum = 0;
    private int count = 0;

    public void add(double value) {
        this.sum += value;
        this.count++;
    }

    public double getMean() {
        if (count == 0) {
            return 0;
        }
        return sum / count;
    }

    public int getCount() {
        return count;
    }

}
