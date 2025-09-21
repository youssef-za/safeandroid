package com.safewomen.app.models;

public class EmergencyContact {
    private int id;
    private String name;
    private String phoneNumber;
    private String relationship;
    private boolean isActive;
    private String createdAt;

    // Constructor
    public EmergencyContact() {
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getRelationship() {
        return relationship;
    }

    public void setRelationship(String relationship) {
        this.relationship = relationship;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    // toString() method for debugging purposes
    @Override
    public String toString() {
        return "EmergencyContact{" +
                "id=" + id + "nombre=" + name + ", phoneNumber='" + phoneNumber + '\'' + ", relationship='" + relationship + '\'' + ", isActive=" + isActive + ", createdAt='" + createdAt + '\'' + '}';
    }
}