package unsw.blackout;

public class File {
    private String filename;
    private String content;
    private int size;
    private int bytesTransfered;
    private boolean transferred;
    private boolean isReceiving;
    private boolean isSending;
    private Satellite satSendTo;
    // private String tobeTransfered;

    
    public File(String filename, String content, int size) {
        this.filename = filename;
        this.content = content;
        this.size = size;
        this.transferred = true;
        this.bytesTransfered = 0;
        this.satSendTo = null;
    }

    public File(String filename){
        this.filename = filename;
        this.content = "";
    }

    public String getFilename() {
        return filename;
    }


    public void setFilename(String filename) {
        this.filename = filename;
    }


    public String getContent() {
        return content;
    }

    public String getFirstNChars(int bytes){
        return getContent().substring(0, bytes);
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void addContent(String chars) {
        content += chars;
    }

    public void removeContent(int bytes){
        content = content.substring(bytes);
    }

    public int getSize() {
        return size;
    }


    public void setSize(int size) {
        this.size = size;
    }


    public int getBytesTransfered() {
        return bytesTransfered;
    }


    public void setBytesTransfered(int bytesTransfered) {
        this.bytesTransfered = bytesTransfered;
    }


    public boolean hasTransferred() {
        return transferred;
    }


    public void setTransferred(boolean transferred) {
        this.transferred = transferred;
    }


    public boolean isReceiving() {
        return isReceiving;
    }


    public void setReceiving(boolean isReceiving) {
        this.isReceiving = isReceiving;
    }


    public boolean isSending() {
        return isSending;
    }


    public void setSending(boolean isSending) {
        this.isSending = isSending;
    }

    // public Satellite getSatSendTo() {
    //     return satSendTo;
    // }

    // public void setSatSendTo(Satellite satSendTo) {
    //     this.satSendTo = satSendTo;
    // }
    

    
    
}
