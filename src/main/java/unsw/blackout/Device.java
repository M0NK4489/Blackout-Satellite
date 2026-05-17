package unsw.blackout;

import unsw.utils.Angle;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;


public abstract class Device {
    private String deviceId;
    private String type;
    private Angle position;
    private double height;
    private ArrayList<File> files;
    private boolean isConnected;
    private double range;



    public Device(String deviceId, String type, Angle position) {
        this.deviceId = deviceId;
        this.type = type;
        this.position = position;
        this.files = null;
        this.height = 69911;
    }



    public String getDeviceId() {
        return deviceId;
    }



    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }



    public String getType() {
        return type;
    }



    public void setType(String type) {
        this.type = type;
    }



    public Angle getPosition() {
        return position;
    }



    public void setPosition(Angle position) {
        this.position = position;
    }



    public ArrayList<File> getFiles() {
        return files;
    }



    public void setFiles(ArrayList<File> files) {
        this.files = files;
    }

    public File getFile(String filename) {
        for (File file : getFiles()){
            if (file.getFilename().equals(filename)) return file;
        }
        return null;
    }



    public double getHeight() {
        return height;
    }



    public double getRange() {
        return range;
    }



    public void setRange(double range) {
        this.range = range;
    }
    
    
}
