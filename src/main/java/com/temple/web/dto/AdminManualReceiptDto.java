package com.temple.web.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record AdminManualReceiptDto(
    @NotBlank @Pattern(regexp = "^(SEVA|HOMA|DONATION|ROOM)$") String category,
    @NotBlank @Size(max = 150) String referenceItemName,
    @NotBlank @Size(min = 2, max = 100) @Pattern(regexp = "^[a-zA-Z .'-]+$") String devoteeName,
    @Size(max = 60) @Pattern(regexp = "^[a-zA-Z .'-]*$") String gotra,
    @NotBlank @Pattern(regexp = "^[0-9+\\- ]{8,15}$") String devoteePhone,
    LocalDate scheduledDate,
    @NotNull @Min(1) @Max(5000000) Integer amountInr,
    @NotBlank @Pattern(regexp = "^(COUNTER_CASH|COUNTER_UPI|CHEQUE)$") String paymentMode,
    @Size(max = 80) String paymentRef
) {}
