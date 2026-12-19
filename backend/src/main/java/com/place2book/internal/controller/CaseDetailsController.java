package com.place2book.internal.controller;

import com.place2book.internal.dto.UpdateCaseDetailsRequest;
import com.place2book.internal.model.CaseDetails;
import com.place2book.internal.service.CaseDetailsService;

import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cases/{caseId}/details")
@Tag(name = "Case details", description = "Editable payout and organizer details on cases")
public class CaseDetailsController {
    private final CaseDetailsService detailsService;

    CaseDetailsController(CaseDetailsService detailsService) {
        this.detailsService = detailsService;
    }

    @GetMapping
    @Operation(summary = "Get editable details for a case")
    @ApiResponse(responseCode = "200", description = "The case details")
    @ApiResponse(responseCode = "404", description = "Case not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public CaseDetails findByCaseId(@PathVariable long caseId) {
        return detailsService.findByCaseId(caseId);
    }

    @PutMapping
    @Operation(summary = "Update editable details for a case")
    @ApiResponse(responseCode = "200", description = "The updated case details")
    @ApiResponse(responseCode = "400", description = "Missing or oversized fields",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Case not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public CaseDetails update(@PathVariable long caseId, @Valid @RequestBody UpdateCaseDetailsRequest request) {
        return detailsService.update(caseId, request);
    }
}
