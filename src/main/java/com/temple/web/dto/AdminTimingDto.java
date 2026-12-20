package com.temple.web.dto;
import jakarta.validation.constraints.*;

public record AdminTimingDto(
    @NotBlank @Size(max = 100) String title,
    @NotBlank @Size(max = 100) String scheduleText,
    @NotBlank @Pattern(regexp = "^(Open|Closed|Special)$") String statusLabel,
    @Min(1) @Max(50) int displayOrder
) {}
