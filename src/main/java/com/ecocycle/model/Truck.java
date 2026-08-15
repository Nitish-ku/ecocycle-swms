package com.ecocycle.model;

public class Truck {
    private int truckId;
    private String plateNumber;
    private String driverName;
    private int capacityKg;
    private String status; // AVAILABLE, ON_ROUTE, MAINTENANCE

    public Truck() {
    }

    public Truck(int truckId, String plateNumber, String driverName, int capacityKg, String status) {
        this.truckId = truckId;
        this.plateNumber = plateNumber;
        this.driverName = driverName;
        this.capacityKg = capacityKg;
        this.status = status;
    }

    public int getTruckId() { return truckId; }
    public void setTruckId(int truckId) { this.truckId = truckId; }

    public String getPlateNumber() { return plateNumber; }
    public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }

    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }

    public int getCapacityKg() { return capacityKg; }
    public void setCapacityKg(int capacityKg) { this.capacityKg = capacityKg; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return plateNumber + " - " + driverName;
    }
}
