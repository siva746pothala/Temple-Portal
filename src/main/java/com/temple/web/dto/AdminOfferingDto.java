package com.temple.web.dto;
import jakarta.validation.constraints.*;

public record AdminOfferingDto(
    @NotBlank @Pattern(regexp = "^(SEVA|HOMA|POOJA)$") String offeringType,
    @NotBlank @Size(max = 120) String name,
    @Size(max = 1000) String description,
    @NotBlank @Size(max = 60) String scheduleTime,
    @NotNull @Min(0) @Max(500000) Integer amountInr
) {}
