package com.temple.web.entity;
import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "gallery_photos")
public class GalleryPhoto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, length = 40)
    private String category = "TEMPLE";

    @Column(name = "image_filename", nullable = false)
    private String imageFilename;

    @Column(name = "uploaded_at", nullable = false)
    private OffsetDateTime uploadedAt = OffsetDateTime.now();

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getImageFilename() { return imageFilename; }
    public void setImageFilename(String imageFilename) { this.imageFilename = imageFilename; }
    public OffsetDateTime getUploadedAt() { return uploadedAt; }
}
