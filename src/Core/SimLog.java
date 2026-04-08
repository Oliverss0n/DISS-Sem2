package Core;

public class SimLog {

    //triedu navrhla AI pre pracu s vypismi

    public enum LogType {
        ARRIVAL,
        GIVE_BOX_START,
        GIVE_BOX_WAIT,
        XRAY_START,
        XRAY_END,
        METAL_CHECK_START,
        METAL_CHECK_FAIL,
        PERSONAL_CHECK_START,
        PERSONAL_CHECK_END,
        PICKUP_BOX,
        DEPARTURE,

        OUTPUT_QUEUE_WAIT,
        BOX_TO_OUTPUT_BELT,
        XRAY_WAIT_FULL_OUTPUT,
        GIVE_BOX_DONE,

        METAL_CHECK_WAIT,

                GIVE_BOX_NEXT,

        OUTPUT_BLOCK_WAIT
    }

    private final double time;
    private final LogType type;
    private final Object[] params;

    public SimLog(double time, LogType type, Object... params) {
        this.time = time;
        this.type = type;
        this.params = params;
    }

    public double getTime() { return time; }
    public LogType getType() { return type; }
    public Object[] getParams() { return params; }
}