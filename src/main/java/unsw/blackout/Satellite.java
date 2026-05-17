package unsw.blackout;


import unsw.utils.Angle;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public abstract class Satellite {

    private String satelliteId;
    private String type;
    private double height;
    private Angle position;
    private double velocity;
    private List<String> devicesSupported = new ArrayList<String>();
    private double range;
    private ArrayList<File> files = new ArrayList<File>();
    private int uploadSpeed;
    private int downloadSpeed;
    private ArrayList<File> receivingFiles = new ArrayList<File>();
    private int bandwidth;

    
    public Satellite(String satelliteId, String type, double height, Angle position) {
        this.satelliteId = satelliteId;
        this.type = type;
        this.height = height;
        this.position = position;
    }


    public String getSatelliteId() {
        return satelliteId;
    }


    public void setSatelliteId(String satelliteId) {
        this.satelliteId = satelliteId;
    }


    public String getType() {
        return type;
    }


    public void setType(String type) {
        this.type = type;
    }


    public double getHeight() {
        return height;
    }


    public void setHeight(double height) {
        this.height = height;
    }


    public Angle getPosition() {
        return position;
    }


    public void setPosition(Angle position) {
        this.position = position;
    }

    

    public double getVelocity() {
        return velocity;
    }


    public void setVelocity(double velocity) {
        this.velocity = velocity;
    }

    // Get position of satellite for next instance
    public void updatePosition() {
        double posDegs = position.toRadians();
        posDegs += toAngular();
        posDegs %= 360;
        position = Angle.fromRadians(posDegs);
    }

    private double toAngular(){
        return velocity/height;
    }

    public boolean isSupported(Device device) {
        for (String type : devicesSupported) {
            if (type.equals(device.getType())) {
                return true;
            }
        }
        return false;
    }

    public void addSupportedDev(String type) {
        devicesSupported.add(type);
    }


    public double getRange() {
        return range;
    }


    public void setRange(double range) {
        this.range = range;
    }


    public ArrayList<File> getFiles() {
        return files;
    }


    public void setFiles(ArrayList<File> files) {
        this.files = files;
    }

    public void addFile(File file) {
        files.add(file);
    }
    public File findFile(String Id){
        for (File file : files){
            if (file.getFilename() == Id){
                return file;
            }
        }
        return null;
    }

    public void remove(File file){
        files.remove(file);
    }

    // Update bytes transferred for next instance
    public void updateBytes(){

        for (File file : files){
            if (file.hasTransferred() == false){

                if (file.isReceiving()){
                    if (file.getBytesTransfered() == file.getSize()) {
                        file.setTransferred(true);
                        return;
                    }
                    for (File f : receivingFiles){
                        if (f.getFilename() == file.getFilename()){
                            file.setBytesTransfered(file.getBytesTransfered() + downloadSpeed/receivingFiles.size());
                            file.addContent(f.getFirstNChars(downloadSpeed/receivingFiles.size()));
                            f.removeContent(downloadSpeed/receivingFiles.size());
                        }
                    }
                    

                }

                else if (file.isSending()){
                    if(file.getBytesTransfered() == file.getSize()){
                        file.setTransferred(true);
                        return;
                    }
                    for (File f : receivingFiles){
                        if (f.getFilename() == file.getFilename()){
                            file.setBytesTransfered(file.getBytesTransfered() + uploadSpeed/receivingFiles.size());
                            file.addContent(f.getContent());
                            f.removeContent(uploadSpeed/receivingFiles.size());
                            file.removeContent(uploadSpeed/receivingFiles.size());
                        }
                    }
                    
                }

            }
        }
        
    }

    public boolean canAddFile(File file){
        return true;
    }


    public int getUploadSpeed() {
        return uploadSpeed;
    }


    public void setUploadSpeed(int uploadSpeed) {
        this.uploadSpeed = uploadSpeed;
    }


    public int getDownloadSpeed() {
        return downloadSpeed;
    }


    public void setDownloadSpeed(int downloadSpeed) {
        this.downloadSpeed = downloadSpeed;
    }

    public File getFile(String filename) {
        for (File file : getFiles()){
            if (file.getFilename().equals(filename)) return file;
        }
        return null;
    }


    public ArrayList<File> getReceivingFiles() {
        return receivingFiles;
    }


    public void setReceivingFiles(ArrayList<File> receivingFiles) {
        this.receivingFiles = receivingFiles;
    }

    public void addReceivingFile(File file){
        receivingFiles.add(file);
    }
    public void removeReceivingFile(File file){
        receivingFiles.remove(file);
    }


    public int getBandwidth() {
        return bandwidth;
    }


    public void setBandwidth(int bandwidth) {
        this.bandwidth = bandwidth;
    }

    
    
}
