package com.ecocycle.model;

public class Complaint {
    private int complaintId;
    private int userId;
    private String citizenName; // populated by JOIN for display
    private Integer binId;      // nullable
    private String binLocation; // populated by JOIN for display
    private String description;
    private String status;      // OPEN, IN_PROGRESS, RESOLVED

    public Complaint() {
    }

    public int getComplaintId() { return complaintId; }
    public void setComplaintId(int complaintId) { this.complaintId = complaintId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getCitizenName() { return citizenName; }
    public void setCitizenName(String citizenName) { this.citizenName = citizenName; }

    public Integer getBinId() { return binId; }
    public void setBinId(Integer binId) { this.binId = binId; }

    public String getBinLocation() { return binLocation; }
    public void setBinLocation(String binLocation) { this.binLocation = binLocation; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
