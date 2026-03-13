package com.jobportal.controller;

import com.jobportal.dto.request.JobRequest;
import com.jobportal.dto.response.ApiResponse;
import com.jobportal.dto.response.ApplicationResponse;
import com.jobportal.dto.response.JobResponse;
import com.jobportal.security.UserPrincipal;
import com.jobportal.service.JobApplicationService;
import com.jobportal.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// =====================================================
// FILE: src/main/java/com/jobportal/controller/JobController.java
// ENDPOINTS:
//   GET    /api/jobs                   → All jobs (PUBLIC)
//   GET    /api/jobs/search            → Search (PUBLIC)
//   GET    /api/jobs/{id}              → Single job (PUBLIC)
//   POST   /api/jobs                   → Create (EMPLOYER)
//   PUT    /api/jobs/{id}              → Update (EMPLOYER/owner)
//   DELETE /api/jobs/{id}              → Soft delete (EMPLOYER/owner)
//   GET    /api/jobs/my-jobs           → My jobs (EMPLOYER)
//   GET    /api/jobs/{id}/applications → Applicants (EMPLOYER/owner)
// =====================================================

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
@Tag(name = "Jobs", description = "Job posting and search")
public class JobController {

    private final JobService jobService;
    private final JobApplicationService applicationService;

    @GetMapping
    @Operation(summary = "Get all active jobs — paginated, no auth required")
    public ResponseEntity<Page<JobResponse>> getAllJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy) {
        return ResponseEntity.ok(jobService.getAllJobs(page, size, sortBy));
    }

    @GetMapping("/search")
    @Operation(summary = "Search jobs by keyword, location, company, jobType")
    public ResponseEntity<Page<JobResponse>> searchJobs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String company,
            @RequestParam(required = false) String jobType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(jobService.searchJobs(keyword, location, company, jobType, page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get job by ID")
    public ResponseEntity<JobResponse> getJobById(@PathVariable Long id) {
        return ResponseEntity.ok(jobService.getJobById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('EMPLOYER')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Create job posting — EMPLOYER only")
    public ResponseEntity<JobResponse> createJob(
            @Valid @RequestBody JobRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(jobService.createJob(request, currentUser));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('EMPLOYER')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Update job — owner only")
    public ResponseEntity<JobResponse> updateJob(
            @PathVariable Long id,
            @Valid @RequestBody JobRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(jobService.updateJob(id, request, currentUser));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('EMPLOYER')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Soft delete job — owner only")
    public ResponseEntity<ApiResponse> deleteJob(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        jobService.deleteJob(id, currentUser);
        return ResponseEntity.ok(new ApiResponse(true, "Job deleted successfully"));
    }

    @GetMapping("/my-jobs")
    @PreAuthorize("hasRole('EMPLOYER')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Get my job postings")
    public ResponseEntity<Page<JobResponse>> getMyJobs(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(jobService.getMyJobs(currentUser, page, size));
    }

    @GetMapping("/{jobId}/applications")
    @PreAuthorize("hasRole('EMPLOYER')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "View applicants for a job — owner only")
    public ResponseEntity<List<ApplicationResponse>> getApplicationsForJob(
            @PathVariable Long jobId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(applicationService.getApplicationsForJob(jobId, currentUser));
    }
}
