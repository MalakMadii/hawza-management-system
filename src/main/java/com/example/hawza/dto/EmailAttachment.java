// EmailAttachment.java
package com.example.hawza.dto;

public class EmailAttachment {
    private String filename;
    private byte[] data;
    private String contentType;  // Add this field

    // Constructor, getters, and setters
    public EmailAttachment(String filename, byte[] data) {
        this.filename = filename;
        this.data = data;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public EmailAttachment(String filename, byte[] data, String contentType) {
        this.filename = filename;
        this.data = data;
        this.contentType = contentType;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public byte[] getData() {
        return data;
    }

    public void setData(byte[] data) {
        this.data = data;
    }
}