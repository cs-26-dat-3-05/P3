package com.place2book.internal.dto;

import com.place2book.internal.model.CaseStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/**
 * Request body for changing the status of a case
 */
public record ChangeStatusRequest(
        @Schema(description = "The new status of the case", example = "ORGANIZER_IDENTIFIED")
        @NotNull
        CaseStatus status) {
}
