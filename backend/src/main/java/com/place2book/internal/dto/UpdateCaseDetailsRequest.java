package com.place2book.internal.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request body for updating the details of a case
 */
public record UpdateCaseDetailsRequest(
        @NotNull @Size(max = 30) String correctRegistrationNumber,
        @NotNull @Size(max = 30) String correctAccountNumber,
        @NotNull @Size(max = 255) String contact,
        @NotNull @Size(max = 320) String email,
        @NotNull @Size(max = 50) String phone) {
}
