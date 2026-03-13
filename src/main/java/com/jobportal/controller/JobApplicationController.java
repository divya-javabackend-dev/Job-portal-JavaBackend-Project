package com.jobportal.controller;

import com.jobportal.dto.request.ApplicationRequest;
import com.jobportal.dto.request.StatusUpdateRequest;
import com.jobportal.dto.response.ApplicationResponse;
import com.jobportal.security.UserPrincipal;
import com.jobportal.service.JobApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// =====================================================
// FILE: src/main/java/com/jobportal/controller/JobApplicationController.java
// ENDPOINTS:
//   POST /api/applications                → Apply (JOBSEEKER)
//   GET  /api/applications/my-applications → My applications (JOBSEEKER)
//   PUT  /api/applications/{id}/status    → Update status (EMPLOYER)
// =====================================================

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
@Tag(name = "Applications", description = "Job application management")
@SecurityRequirement(name = "bearerAuth")
public class JobApplicationController {

    private final JobApplicationService applicationService;

    @PostMapping
    @PreAuthorize("hasRole('JOBSEEKER')")
    @Operation(summary = "Apply to a job — JOBSEEKER only")
    public ResponseEntity<ApplicationResponse> applyToJob(
            @Valid @RequestBody ApplicationRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(applicationService.applyToJob(request.getJobId(), currentUser));
    }

    @GetMapping("/my-applications")
    @PreAuthorize("hasRole('JOBSEEKER')")
    @Operation(summary = "View all my applications")
    public ResponseEntity<List<ApplicationResponse>> getMyApplications(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(applicationService.getMyApplications(currentUser));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('EMPLOYER')")
    @Operation(summary = "Update application status — EMPLOYER only")
    public ResponseEntity<ApplicationResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(
            applicationService.updateApplicationStatus(id, request.getStatus(), currentUser)
        );
    }
}
