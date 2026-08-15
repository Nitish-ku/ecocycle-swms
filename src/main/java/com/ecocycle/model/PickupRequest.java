package com.ecocycle.model;

import java.sql.Date;

public class PickupRequest {
    private int requestId;
    private int userId;
    private String citizenName; // populated by JOIN for display, not a DB column
    private String address;
    private String wasteType;   // GENERAL, RECYCLABLE, ORGANIC, HAZARDOUS
    private Date preferredDate;
    private String status;      // PENDING, ASSIGNED, COLLECTED, CANCELLED
    private Integer truckId;    // nullable
    private String truckPlate;  // populated by JOIN for display

    public PickupRequest() {
    }

    public int getRequestId() { return requestId; }
    public void setRequestId(int requestId) { this.requestId = requestId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getCitizenName() { return citizenName; }
    public void setCitizenName(String citizenName) { this.citizenName = citizenName; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getWasteType() { return wasteType; }
    public void setWasteType(String wasteType) { this.wasteType = wasteType; }

    public Date getPreferredDate() { return preferredDate; }
    public void setPreferredDate(Date preferredDate) { this.preferredDate = preferredDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getTruckId() { return truckId; }
    public void setTruckId(Integer truckId) { this.truckId = truckId; }

    public String getTruckPlate() { return truckPlate; }
    public void setTruckPlate(String truckPlate) { this.truckPlate = truckPlate; }
}
