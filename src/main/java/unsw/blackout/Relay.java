package unsw.blackout;

import unsw.utils.Angle;
import java.util.List;
import java.util.ArrayList;

public class Relay extends Satellite{
    public Relay(String satelliteId, String type, double height, Angle position) {
        super(satelliteId, type, height, position);

        if(getPosition().toDegrees() >= 165){
            setVelocity(-1500);
        }
        else if (getPosition().toDegrees() < 165) {
            setVelocity(1500);
        }
        addSupportedDev("HandheldDevice");
        addSupportedDev("LaptopDevice");
        addSupportedDev("DesktopDevice");
        setRange(300000);
    }
    
    @Override
    public void updatePosition() {
        super.updatePosition();
        if (getPosition().toDegrees() >= 190) {
            setVelocity(-1500);
        }
        if (getPosition().toDegrees() <= 140) {
            setVelocity(1500);
        }
    }

    @Override
    public void addFile(File file){
        return;
    }
}
