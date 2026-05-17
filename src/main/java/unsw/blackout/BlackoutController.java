package unsw.blackout;

import java.lang.ModuleLayer.Controller;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

import unsw.blackout.FileTransferException.VirtualFileAlreadyExistsException;
import unsw.blackout.FileTransferException.VirtualFileNoBandwidthException;
import unsw.blackout.FileTransferException.VirtualFileNoStorageSpaceException;
import unsw.blackout.FileTransferException.VirtualFileNotFoundException;
import unsw.response.models.EntityInfoResponse;
import unsw.response.models.FileInfoResponse;
import unsw.utils.Angle;
import unsw.utils.MathsHelper;

public class BlackoutController { 
    private ArrayList<Satellite> satellites = new ArrayList<Satellite>();
    private ArrayList<Device> devices = new ArrayList<Device>();   

    public void createDevice(String deviceId, String type, Angle position) {
        if (type.equals("HandheldDevice")) {
            Handheld device = new Handheld(deviceId, type, position);
            devices.add(device);
        }

        else if (type.equals("LaptopDevice")){
            Laptop device = new Laptop(deviceId, type, position);
            devices.add(device);
        }

        else if (type.equals("DesktopDevice")) {
            Desktop device = new Desktop(deviceId, type, position);
            devices.add(device);
        }

        // TODO: Task 1a)
    }

    public void removeDevice(String deviceId) {
        for (Device device : devices) {
            if (device.getDeviceId().equals(deviceId)){
                devices.remove(device);
                break;
            }
        }
    }

    public void createSatellite(String satelliteId, String type, double height, Angle position) {
        if (type.equals("StandardSatellite")) {
            Standard satellite = new Standard(satelliteId, type, height, position);
            satellites.add(satellite);
        }

        else if (type.equals("TeleportingSatellite")) {
            Teleporting satellite = new Teleporting(satelliteId, type, height, position);
            satellites.add(satellite);
        }

        else if (type.equals("RelaySatellite")) {
            Relay satellite = new Relay(satelliteId, type, height, position);
            satellites.add(satellite);
        }
    }

    public void removeSatellite(String satelliteId) {
        for (Satellite satellite : satellites) {
            if (satellite.getSatelliteId().equals(satelliteId)){
                satellites.remove(satellite);
                break;
            }
        }
        // TODO: Task 1d)
    }

    public List<String> listDeviceIds() {
        List<String> deviceIds = new ArrayList<String>();
        for (Device device : devices) {
            deviceIds.add(device.getDeviceId()); 
        }
        return deviceIds;
    }

    public List<String> listSatelliteIds() {
        List<String> satelliteIds = new ArrayList<String>();
        for (Satellite satellite : satellites) {
            satelliteIds.add(satellite.getSatelliteId()); 
        }
        return satelliteIds;
    }

    public void addFileToDevice(String deviceId, String filename, String content) {
        File newFile = new File(filename, content, content.length());
        for (Device device : devices) {
            if(device.getDeviceId().equals(deviceId)) {
                ArrayList<File> files = new ArrayList<File>();
                files.add(newFile);
                device.setFiles(files);
                break;
            }
        }
        // TODO: Task 1g)
    }

    public EntityInfoResponse getInfo(String id) {
        Device selectedDevice = null;
        Satellite selectedSatellite = null;
        for (Device device : devices) {
            if (device.getDeviceId() == id){
                selectedDevice = device;
                Map<String, FileInfoResponse> files = new HashMap<>();
                ArrayList<File> devFiles = device.getFiles();
                if (devFiles == null) {
                    return new EntityInfoResponse(selectedDevice.getDeviceId(), selectedDevice.getPosition(), selectedDevice.getHeight(), selectedDevice.getType());
                }
                else {
                    for (File file : devFiles){
                        FileInfoResponse info = new FileInfoResponse(file.getFilename(), file.getContent(), file.getSize(), true);
                        files.put(file.getFilename(), info);
                    }
                    return new EntityInfoResponse(selectedDevice.getDeviceId(), selectedDevice.getPosition(), selectedDevice.getHeight(), selectedDevice.getType(), files);
                }
                
            }
        }


        for (Satellite satellite : satellites) {
            if (satellite.getSatelliteId() == id) {
                selectedSatellite = satellite;
                Map<String, FileInfoResponse> files = new HashMap<>();
                ArrayList<File> satFiles = satellite.getFiles();
                if (satFiles == null) {
                    return new EntityInfoResponse(selectedSatellite.getSatelliteId(), selectedSatellite.getPosition(), selectedSatellite.getHeight(), selectedSatellite.getType());
                }
                else {
                    for (File file : satFiles){
                        FileInfoResponse info = new FileInfoResponse(file.getFilename(), file.getContent(), file.getSize(), file.hasTransferred());
                        files.put(file.getFilename(), info);
                    }
                    return new EntityInfoResponse(selectedSatellite.getSatelliteId(), selectedSatellite.getPosition(), selectedSatellite.getHeight(), selectedSatellite.getType(), files);
                }
                
                //return new EntityInfoResponse(selectedSatellite.getSatelliteId(), selectedSatellite.getPosition(), selectedSatellite.getHeight(), selectedSatellite.getType());
            }
        }

        // TODO: Task 1h)
        return null;
    }

    public void simulate() {
        currentSatPos();
        currentBytesTransferred();

        

        // TODO: Task 2a)
    }

    /**
     * Simulate for the specified number of minutes.
     * You shouldn't need to modify this function.
     */
    public void simulate(int numberOfMinutes) {
        for (int i = 0; i < numberOfMinutes; i++) {
            simulate();
        }
    }

    public List<String> communicableEntitiesInRange(String id) {
        // TODO: Task 2 b)
        List<String> entities = new ArrayList<String>();

        if (isSat(id)){
            Satellite satellite = findSatellite(id);
            for (Device device : devices) {
                boolean isVisible = MathsHelper.isVisible(satellite.getHeight(), satellite.getPosition(), device.getPosition());
                double distance = MathsHelper.getDistance(satellite.getHeight(), satellite.getPosition(), device.getPosition());
                double maxRange = Math.max(satellite.getRange(), device.getRange());

                if (isVisible == true && distance <= maxRange && satellite.isSupported(device)) entities.add(device.getDeviceId());
            }
            for (Satellite otherSat : satellites){
                if (otherSat.equals(satellite)) continue;
                boolean isVisible = MathsHelper.isVisible(satellite.getHeight(), satellite.getPosition(), otherSat.getHeight(), otherSat.getPosition());
                double distance = MathsHelper.getDistance(satellite.getHeight(), satellite.getPosition(), otherSat.getHeight(), otherSat.getPosition());
                double maxRange = Math.max(satellite.getRange(), otherSat.getRange());

                if (isVisible == true && distance <= maxRange) entities.add(otherSat.getSatelliteId());
            }
            return entities;
        }

        else if (isDev(id)){
            Device device = findDevice(id);
            if (device.getDeviceId().equals(id)){
                for (Satellite satellite : satellites) {
                    boolean isVisible = MathsHelper.isVisible(satellite.getHeight(), satellite.getPosition(), device.getPosition());
                    double distance = MathsHelper.getDistance(satellite.getHeight(), satellite.getPosition(), device.getPosition());
                    double maxRange = Math.max(satellite.getRange(), device.getRange());

                    if (isVisible == true && distance <= maxRange && satellite.isSupported(device)) entities.add(satellite.getSatelliteId());
                }
                return entities;
            }
        }
        return new ArrayList<>();
    }
        

    public void sendFile(String fileName, String fromId, String toId) throws FileTransferException {
        File newFile = new File(fileName, "", 0);
        File actualFile;
        Satellite fromSat;
        Device fromDev;
        Satellite toSat = findSatellite(toId);
        boolean inRange = false;

        
        // For files from satellites
        if (isSat(fromId)){
            fromSat = findSatellite(fromId);
            actualFile = findSatellite(fromId).getFile(fileName);

            // Check if file exists
            if (actualFile == null){
                throw new VirtualFileNotFoundException("File not found");
            }
            //actualFile.setSatSendTo(toSat);
            // Check if it already has the file
            for (File file : toSat.getFiles()){
                if (file.getFilename() == fileName){
                    throw new VirtualFileAlreadyExistsException("File already exists");
                }
            }

            // Get visibility and distance for range
            boolean isVisible = MathsHelper.isVisible(fromSat.getHeight(), fromSat.getPosition(), toSat.getHeight(), toSat.getPosition());
            double distance = MathsHelper.getDistance(fromSat.getHeight(), fromSat.getPosition(), toSat.getHeight(), toSat.getPosition());
            double maxRange = Math.min(fromSat.getRange(), toSat.getRange());

            //Check if sats are both visible and in range
            if (isVisible == true && distance <= maxRange) {
                if (inRange == true){
                    newFile.setSize(actualFile.getSize());
                    newFile.setTransferred(false);
                    newFile.setReceiving(true);
    
                    toSat.addReceivingFile(actualFile);
    
                    toSat.addFile(newFile);
                    // if(toSat.canAddFile(actualFile) == true) return;
                    // else {
                    //     toSat.remove(newFile);
                    //     throw new VirtualFileNoBandwidthException("Not enough bandwidth");
                    // }
                }
            }
            // if not in range or visible, see if a relay can be used
            else {
                ArrayList<Satellite> fromRelays = findRelaysInRange(fromSat, null);
                ArrayList<Satellite> toRelays = findRelaysInRange(toSat, null);
                for (Satellite relay : fromRelays){
                    if (toRelays.contains(relay)){
                        newFile.setSize(actualFile.getSize());
                        newFile.setTransferred(false);
                        newFile.setReceiving(true);
        
                        toSat.addReceivingFile(actualFile);
        
                        toSat.addFile(newFile);
                    }
                }
            }


            
        }

        else if (isDev(fromId)){
            fromDev = findDevice(fromId);
            actualFile = findDevice(fromId).getFile(fileName);

            // Check if file exists
            if (actualFile == null){
                throw new VirtualFileNotFoundException("File not found");
            }

            // Check if it already has the file
            for (File file : toSat.getFiles()){
                if (file.getFilename() == fileName){
                    throw new VirtualFileAlreadyExistsException("File already exists");
                }
            }

            // Get visibility and distance for range
            boolean isVisible = MathsHelper.isVisible(toSat.getHeight(), toSat.getPosition(), fromDev.getPosition());
            double distance = MathsHelper.getDistance(toSat.getHeight(), toSat.getPosition(), fromDev.getPosition());
            double maxRange = Math.min(toSat.getRange(), fromDev.getRange());

            //Check if dev and sat are both visible and in range and if the dev is supported by the satellite
            if (isVisible == true && distance <= maxRange && toSat.isSupported(fromDev)) {
                newFile.setSize(actualFile.getSize());
                newFile.setTransferred(false);
                newFile.setReceiving(true);
                if(toSat.isSupported(fromDev)){
                    toSat.addReceivingFile(actualFile);
                    toSat.addFile(newFile);
                    // if(toSat.canAddFile(actualFile) == true) return;
                    // else {
                    //     toSat.remove(newFile);
                    //     throw new VirtualFileNoBandwidthException("Not enough bandwidth");
                    // }
                }
            }
            // if not in range or visible or supported, see if a relay can be used
            else {
                ArrayList<Satellite> fromRelays = findRelaysInRange(null, fromDev);
                ArrayList<Satellite> toRelays = findRelaysInRange(toSat, null);
                for (Satellite relay : fromRelays){
                    if (toRelays.contains(relay)){
                        newFile.setSize(actualFile.getSize());
                        newFile.setTransferred(false);
                        newFile.setReceiving(true);
        
                        toSat.addReceivingFile(actualFile);
        
                        toSat.addFile(newFile);
                    }
                }
            }

            
        }
        else return;

        // TODO: Task 2 c)
    }

    public void createDevice(String deviceId, String type, Angle position, boolean isMoving) {
        createDevice(deviceId, type, position);
        // TODO: Task 3
    }

    public void createSlope(int startAngle, int endAngle, int gradient) {
        // TODO: Task 3
        // If you are not completing Task 3 you can leave this method blank :)
    }



    // Helpers
    private void currentSatPos() {
        for (Satellite satellite : satellites){
            satellite.updatePosition();
        }
    }



    private Device findDevice(String deviceId){
        for(Device device : devices) {
            if (device.getDeviceId().equals(deviceId)){
                return device;
            }
        }
        return null;
    }

    private Satellite findSatellite(String satelliteId){
        for(Satellite satellite : satellites) {
            if(satellite.getSatelliteId().equals(satelliteId)){
                return satellite;
            }
        }
        return null;
    }

    private boolean isSat(String id){
        Satellite satellite = findSatellite(id);
        if (satellite != null) return true;
        else return false;
    }

    private boolean isDev(String id){
        Device device = findDevice(id);
        if (device != null) return true;
        else return false;
    }

    private void currentBytesTransferred(){
        for (Satellite satellite : satellites){
            satellite.updateBytes();
        }
    }

    private ArrayList<Satellite> findRelaysInRange(Satellite fromSat, Device fromDev){
        ArrayList<Satellite> relays = new ArrayList<Satellite>();
        boolean isVisible;
        double distance;
        double maxRange;
        for (Satellite satellite : satellites){
            if (satellite.getType() == "RelaySatellite"){
                if (fromSat == null){
                    isVisible = MathsHelper.isVisible(satellite.getHeight(), satellite.getPosition(), fromDev.getPosition());
                    distance = MathsHelper.getDistance(satellite.getHeight(), satellite.getPosition(), fromDev.getPosition());
                    maxRange = Math.min(satellite.getRange(), fromDev.getRange());
                    if (isVisible == true && distance <= maxRange) relays.add(satellite);
                    
                }
                else if (fromDev == null){
                    isVisible = MathsHelper.isVisible(satellite.getHeight(), satellite.getPosition(), fromSat.getHeight(), fromSat.getPosition());
                    distance = MathsHelper.getDistance(satellite.getHeight(), satellite.getPosition(), fromSat.getHeight(), fromSat.getPosition());
                    maxRange = Math.min(satellite.getRange(), fromSat.getRange());
                    if (isVisible == true && distance <= maxRange) relays.add(satellite);
                }
            }
        }
        return relays;

    }

}