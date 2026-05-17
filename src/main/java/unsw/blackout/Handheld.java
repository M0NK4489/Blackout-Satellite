package unsw.blackout;

import unsw.utils.Angle;


public class Handheld extends Device {
    public Handheld(String deviceId, String type, Angle position) {
        super(deviceId, type, position);
        setRange(50000);
    }
}
