package com.temple.web.dto;
import jakarta.validation.constraints.*;

public record DonationDto(
    @NotBlank @Size(max = 80) String purpose,
    @NotBlank @Size(min = 2, max = 100) @Pattern(regexp = "^[a-zA-Z .'-]+$")
    String devoteeName,
    @Size(max = 60) @Pattern(regexp = "^[a-zA-Z .'-]*$")
    String gotra,
    @NotBlank @Pattern(regexp = "^[0-9+\\- ]{8,15}$")
    String devoteePhone,
    @NotNull @Min(11) @Max(1000000)
    Integer amountInr
) {}
