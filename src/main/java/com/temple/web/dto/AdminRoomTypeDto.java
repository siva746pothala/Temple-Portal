package com.temple.web.dto;
import jakarta.validation.constraints.*;

public record AdminRoomTypeDto(
    @NotBlank @Size(max = 100) String roomName,
    @Size(max = 1000) String description,
    @NotNull @Min(1) @Max(20) Integer capacity,
    @NotNull @Min(0) @Max(100000) Integer tariffPerDayInr,
    @NotNull @Min(1) @Max(500) Integer totalRooms
) {}
