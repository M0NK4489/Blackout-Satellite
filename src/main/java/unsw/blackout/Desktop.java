package unsw.blackout;

import unsw.utils.Angle;

public class Desktop extends Device {
    public Desktop(String deviceId, String type, Angle position) {
        super(deviceId, type, position);
        setRange(200000);
    }
    
}
