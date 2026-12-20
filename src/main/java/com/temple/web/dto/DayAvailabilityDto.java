package com.temple.web.dto;
import java.time.LocalDate;

public record DayAvailabilityDto(
    LocalDate date,
    int dayOfMonth,
    int bookedRooms,
    int totalRooms,
    String status
) {}
