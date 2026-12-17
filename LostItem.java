package com.lostfound.model;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * Represents a reported lost item in the lost_items table.
 */
public class LostItem {
    private int lostId;
    private int userId;
    private String itemName;
    private String category;
    private String description;
    private Date dateLost;
    private String locationLost;
    private String imagePath;
    private String contactDetails;
    private String status;
    private Timestamp createdAt;
    private String reporterName;

    public LostItem() {}

    public int getLostId() { return lostId; }
    public void setLostId(int lostId) { this.lostId = lostId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Date getDateLost() { return dateLost; }
    public void setDateLost(Date dateLost) { this.dateLost = dateLost; }

    public String getLocationLost() { return locationLost; }
    public void setLocationLost(String locationLost) { this.locationLost = locationLost; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getContactDetails() { return contactDetails; }
    public void setContactDetails(String contactDetails) { this.contactDetails = contactDetails; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getReporterName() { return reporterName; }
    public void setReporterName(String reporterName) { this.reporterName = reporterName; }
}
