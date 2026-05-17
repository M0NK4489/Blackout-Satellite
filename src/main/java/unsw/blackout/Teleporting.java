package unsw.blackout;

import unsw.utils.Angle;
import java.util.List;
import java.util.ArrayList;

public class Teleporting extends Satellite{
    public Teleporting(String satelliteId, String type, double height, Angle position) {
        super(satelliteId, type, height, position);
        setVelocity(1000);
        addSupportedDev("HandheldDevice");
        addSupportedDev("LaptopDevice");
        addSupportedDev("DesktopDevice");
        setRange(200000);
        setDownloadSpeed(15);
        setUploadSpeed(10);
    }

    @Override
    public void updatePosition() {
        super.updatePosition();
        if (getPosition().toDegrees() >= 180) {
            setPosition(Angle.fromDegrees(0));
            setVelocity(-1 * getVelocity());
        }
    }

    @Override
    public boolean canAddFile(File file){
        List<File> files = getFiles();
        int totalBytes = 0;
        int bandwidth = getBandwidth();
        for(File f : files){
            totalBytes += f.getSize();
        }
        if (totalBytes >= bandwidth) return false;
        else if (totalBytes + file.getSize() <= bandwidth) {
            return true;
        } 
        return false;
    }


    @Override
    public void addFile(File file){
        List<File> files = getFiles();
        int totalBytes = 0;
        for(File f : files){
            totalBytes += f.getSize();
        }
        if (totalBytes >= 200) return;
        else if (totalBytes + file.getSize() <= 200) {
            super.addFile(file);
        } 
    }
}
