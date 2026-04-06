package Event;

import Core.EventCore;

public class EndWarmUp extends Event {
    public EndWarmUp(double time, EventCore eventCore) {
        super(time, eventCore);
    }

    @Override
    public void execute() {
        this.eventCore.resetStatistics();
    }
}
