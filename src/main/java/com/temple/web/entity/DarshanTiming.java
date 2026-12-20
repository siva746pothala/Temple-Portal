package com.temple.web.entity;
import jakarta.persistence.*;

@Entity
@Table(name = "darshan_timings")
public class DarshanTiming {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(name = "schedule_text", nullable = false, length = 100)
    private String scheduleText;

    @Column(name = "status_label", nullable = false, length = 30)
    private String statusLabel = "Open";

    @Column(name = "display_order", nullable = false)
    private int displayOrder = 1;

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getScheduleText() { return scheduleText; }
    public void setScheduleText(String scheduleText) { this.scheduleText = scheduleText; }
    public String getStatusLabel() { return statusLabel; }
    public void setStatusLabel(String statusLabel) { this.statusLabel = statusLabel; }
    public int getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(int displayOrder) { this.displayOrder = displayOrder; }
}
