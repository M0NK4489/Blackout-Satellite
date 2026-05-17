package unsw.blackout;

import unsw.utils.Angle;
import java.util.List;
import java.util.ArrayList;

public class Standard extends Satellite{

    public Standard(String satelliteId, String type, double height, Angle position) {
        super(satelliteId, type, height, position);
        setVelocity(-2500);
        addSupportedDev("HandheldDevice");
        addSupportedDev("LaptopDevice");
        setRange(150000);
        setUploadSpeed(1);
        setDownloadSpeed(1);
        setBandwidth(80);
    }

    // @Override
    // public void updateBytes(){
    //     for(File file : )
    //     file.setTransfered(file.getBytesTransfered() + getDownloadSpeed());
    // }

    @Override
    public boolean canAddFile(File file){
        List<File> files = getFiles();
        int bandwidth = getBandwidth();
        int totalBytes = 0;
        for(File f : files){
            totalBytes += f.getSize();
        }
        if (files.size() >= 3 || totalBytes + file.getSize() >= bandwidth) return false;
        else {
            super.canAddFile(file);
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
        if (files.size() >= 3 || totalBytes >= 80) return;
        else if (files.size() < 3 && totalBytes + file.getSize() <= 80) {
            super.addFile(file);
        }
    }

    
}
