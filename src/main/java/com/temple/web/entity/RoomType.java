package com.temple.web.entity;
import jakarta.persistence.*;

@Entity
@Table(name = "room_types")
public class RoomType {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "room_name", nullable = false, length = 100)
    private String roomName;

    private String description;

    @Column(nullable = false)
    private int capacity;

    @Column(name = "tariff_per_day_inr", nullable = false)
    private int tariffPerDayInr;

    @Column(name = "total_rooms", nullable = false)
    private int totalRooms;

    @Column(name = "image_filename", nullable = false)
    private String imageFilename = "";

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    public Long getId() { return id; }
    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public int getTariffPerDayInr() { return tariffPerDayInr; }
    public void setTariffPerDayInr(int tariffPerDayInr) { this.tariffPerDayInr = tariffPerDayInr; }
    public int getTotalRooms() { return totalRooms; }
    public void setTotalRooms(int totalRooms) { this.totalRooms = totalRooms; }
    public String getImageFilename() { return imageFilename; }
    public void setImageFilename(String imageFilename) { this.imageFilename = imageFilename; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { this.isActive = active; }
}
