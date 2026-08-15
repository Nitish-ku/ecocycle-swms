package com.ecocycle.model;

public class Bin {
    private int binId;
    private String location;
    private String area;
    private int capacityLiters;
    private String status; // OK, FULL, DAMAGED

    public Bin() {
    }

    public Bin(int binId, String location, String area, int capacityLiters, String status) {
        this.binId = binId;
        this.location = location;
        this.area = area;
        this.capacityLiters = capacityLiters;
        this.status = status;
    }

    public int getBinId() { return binId; }
    public void setBinId(int binId) { this.binId = binId; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public int getCapacityLiters() { return capacityLiters; }
    public void setCapacityLiters(int capacityLiters) { this.capacityLiters = capacityLiters; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "Bin #" + binId + " - " + location + " (" + area + ")";
    }
}
