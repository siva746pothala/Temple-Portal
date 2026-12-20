package com.temple.web.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record OfferingBookingDto(
    @NotNull Long offeringId,
    @NotBlank @Size(min = 2, max = 100) @Pattern(regexp = "^[a-zA-Z .'-]+$")
    String devoteeName,
    @Size(max = 60) @Pattern(regexp = "^[a-zA-Z .'-]*$")
    String gotra,
    @NotBlank @Pattern(regexp = "^[0-9+\\- ]{8,15}$")
    String devoteePhone,
    @NotNull @FutureOrPresent
    LocalDate scheduledDate
) {}
