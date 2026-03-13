package com.jobportal.service;

import com.jobportal.dto.response.ApplicationResponse;
import com.jobportal.entity.*;
import com.jobportal.exception.BadRequestException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.exception.UnauthorizedException;
import com.jobportal.repository.JobApplicationRepository;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.UserRepository;
import com.jobportal.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

// =====================================================
// FILE: src/main/java/com/jobportal/service/JobApplicationService.java
//
// CONCEPT: Transactions + Business Logic (Madan Reddy - Databases & JPA)
// PURPOSE: Manages full job application lifecycle
//
// BUSINESS RULES ENFORCED:
//   1. Job must be active to accept applications
//   2. Cannot apply to your own job posting
//   3. Cannot apply twice to the same job (DB constraint + code check)
//   4. Only the job owner can update application status
// =====================================================

@Service
@RequiredArgsConstructor
@Slf4j
public class JobApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    @Transactional
    public ApplicationResponse applyToJob(Long jobId, UserPrincipal currentUser) {

        Job job = jobRepository.findById(jobId)
            .orElseThrow(() -> new ResourceNotFoundException("Job", "id", jobId));

        if (!job.getIsActive()) {
            throw new BadRequestException("This job is no longer accepting applications");
        }

        User applicant = userRepository.findById(currentUser.getId()).orElseThrow();

        if (job.getPostedBy().getId().equals(applicant.getId())) {
            throw new BadRequestException("You cannot apply to your own job posting");
        }

        if (applicationRepository.existsByJobAndApplicant(job, applicant)) {
            throw new BadRequestException("You have already applied to this job");
        }

        JobApplication application = JobApplication.builder()
            .job(job)
            .applicant(applicant)
            .status(ApplicationStatus.APPLIED)
            .build();

        JobApplication saved = applicationRepository.save(application);
        log.info("New application: {} applied to job id={}", applicant.getEmail(), jobId);

        emailService.sendApplicationConfirmation(
            applicant.getEmail(), applicant.getName(),
            job.getTitle(), job.getCompany()
        );

        return mapToApplicationResponse(saved);
    }

    public List<ApplicationResponse> getMyApplications(UserPrincipal currentUser) {
        User applicant = userRepository.findById(currentUser.getId()).orElseThrow();
        return applicationRepository.findByApplicant(applicant)
            .stream().map(this::mapToApplicationResponse).collect(Collectors.toList());
    }

    public List<ApplicationResponse> getApplicationsForJob(Long jobId, UserPrincipal currentUser) {
        Job job = jobRepository.findById(jobId)
            .orElseThrow(() -> new ResourceNotFoundException("Job", "id", jobId));

        if (!job.getPostedBy().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You can only view applications for your own jobs");
        }

        return applicationRepository.findByJob(job)
            .stream().map(this::mapToApplicationResponse).collect(Collectors.toList());
    }

    @Transactional
    public ApplicationResponse updateApplicationStatus(Long applicationId,
                                                        ApplicationStatus newStatus,
                                                        UserPrincipal currentUser) {
        JobApplication application = applicationRepository.findById(applicationId)
            .orElseThrow(() -> new ResourceNotFoundException("Application", "id", applicationId));

        if (!application.getJob().getPostedBy().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You can only update applications for your own jobs");
        }

        application.setStatus(newStatus);
        JobApplication updated = applicationRepository.save(application);

        log.info("Application id={} status updated to {} by {}",
            applicationId, newStatus, currentUser.getEmail());

        emailService.sendStatusUpdateEmail(
            application.getApplicant().getEmail(),
            application.getApplicant().getName(),
            application.getJob().getTitle(),
            application.getJob().getCompany(),
            newStatus.name()
        );

        return mapToApplicationResponse(updated);
    }

    private ApplicationResponse mapToApplicationResponse(JobApplication app) {
        return ApplicationResponse.builder()
            .id(app.getId())
            .status(app.getStatus())
            .appliedAt(app.getAppliedAt())
            .updatedAt(app.getUpdatedAt())
            .jobId(app.getJob().getId())
            .jobTitle(app.getJob().getTitle())
            .company(app.getJob().getCompany())
            .location(app.getJob().getLocation())
            .applicantId(app.getApplicant().getId())
            .applicantName(app.getApplicant().getName())
            .applicantEmail(app.getApplicant().getEmail())
            .build();
    }
}
