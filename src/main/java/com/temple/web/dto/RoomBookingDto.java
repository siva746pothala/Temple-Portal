package com.temple.web.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record RoomBookingDto(
    @NotNull Long roomTypeId,
    @NotBlank @Size(min = 2, max = 100) @Pattern(regexp = "^[a-zA-Z .'-]+$")
    String devoteeName,
    @NotBlank @Pattern(regexp = "^[0-9+\\- ]{8,15}$")
    String devoteePhone,
    @NotNull @FutureOrPresent LocalDate checkInDate,
    @NotNull @Future LocalDate checkOutDate,
    @NotNull @Min(1) @Max(5) Integer numRooms
) {}
