package com.temple.web.entity;
import jakarta.persistence.*;

@Entity
@Table(name = "temple_offerings")
public class TempleOffering {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "offering_type", nullable = false, length = 20)
    private String offeringType;

    @Column(nullable = false, length = 120)
    private String name;

    private String description;

    @Column(name = "schedule_time", nullable = false, length = 60)
    private String scheduleTime;

    @Column(name = "amount_inr", nullable = false)
    private int amountInr;

    @Column(name = "image_filename", nullable = false)
    private String imageFilename = "";

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    public Long getId() { return id; }
    public String getOfferingType() { return offeringType; }
    public void setOfferingType(String offeringType) { this.offeringType = offeringType; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getScheduleTime() { return scheduleTime; }
    public void setScheduleTime(String scheduleTime) { this.scheduleTime = scheduleTime; }
    public int getAmountInr() { return amountInr; }
    public void setAmountInr(int amountInr) { this.amountInr = amountInr; }
    public String getImageFilename() { return imageFilename; }
    public void setImageFilename(String imageFilename) { this.imageFilename = imageFilename; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { this.isActive = active; }
}
