package com.place2book.internal.dto;

import com.place2book.internal.model.CaseStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/**
 * Body for changing the status of a case. Who made the change is taken from
 * the user who is logged in with SSO, not from the body.
 */
public record ChangeStatusRequest(
        @Schema(description = "The new status of the case", example = "ORGANIZER_IDENTIFIED")
        @NotNull
        CaseStatus status) {
}
