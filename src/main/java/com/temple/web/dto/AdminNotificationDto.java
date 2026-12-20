package com.temple.web.dto;
import jakarta.validation.constraints.*;

public record AdminNotificationDto(
    @NotBlank @Size(max = 150) String title,
    @NotBlank @Size(max = 1000) String message,
    @NotBlank @Pattern(regexp = "^(NORMAL|URGENT|FESTIVAL)$") String priority
) {}
