package unsw.blackout;

import unsw.utils.Angle;

public class Laptop extends Device {
    public Laptop(String deviceId, String type, Angle position) {
        super(deviceId, type, position);
        setRange(100000);
    }
    
}
