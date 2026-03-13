package com.jobportal.service;

import com.jobportal.dto.request.JobRequest;
import com.jobportal.dto.response.JobResponse;
import com.jobportal.entity.Job;
import com.jobportal.entity.User;
import com.jobportal.exception.BadRequestException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.exception.UnauthorizedException;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.UserRepository;
import com.jobportal.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// =====================================================
// FILE: src/main/java/com/jobportal/service/JobService.java
//
// CONCEPT: Caching + Transactions + Business Logic
//          (Madan Reddy - Production-Ready Features + Databases & JPA)
//
// CACHING EXPLAINED:
//   @Cacheable("jobs")
//     → First call: hits DB, stores result in cache
//     → Next calls: returns from cache (no DB hit!)
//     → Cache key is auto-generated from method parameters
//
//   @CacheEvict(allEntries = true)
//     → When a job is created/updated/deleted, cache becomes stale
//     → This annotation clears the cache so next read is fresh from DB
//
// WHY CACHE JOBS?
//   GET /api/jobs is called by EVERYONE, all the time
//   Without cache: 1000 users = 1000 DB queries per minute
//   With cache:    1000 users = 1 DB query per minute (huge performance gain!)
// =====================================================

@Service
@RequiredArgsConstructor
@Slf4j
public class JobService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    // ─── CREATE ───────────────────────────────────────────────────────────────

    @Transactional
    @CacheEvict(value = {"jobs", "jobSearch"}, allEntries = true) // Clear cache after new job
    public JobResponse createJob(JobRequest request, UserPrincipal currentUser) {

        if (request.getSalaryMin() != null && request.getSalaryMax() != null) {
            if (request.getSalaryMin().compareTo(request.getSalaryMax()) > 0) {
                throw new BadRequestException("Minimum salary cannot be greater than maximum salary");
            }
        }

        User employer = userRepository.findById(currentUser.getId()).orElseThrow();

        Job job = Job.builder()
            .title(request.getTitle())
            .description(request.getDescription())
            .company(request.getCompany())
            .location(request.getLocation())
            .jobType(request.getJobType())
            .salaryMin(request.getSalaryMin())
            .salaryMax(request.getSalaryMax())
            .postedBy(employer)
            .isActive(true)
            .build();

        Job saved = jobRepository.save(job);
        log.info("New job created: '{}' by {}", saved.getTitle(), employer.getEmail());
        return mapToJobResponse(saved);
    }

    // ─── READ ALL (with caching) ──────────────────────────────────────────────

    @Cacheable("jobs") // Cache this result — same page/size/sortBy = no DB hit
    public Page<JobResponse> getAllJobs(int page, int size, String sortBy) {
        log.debug("Fetching jobs from DB (page={}, size={}, sort={})", page, size, sortBy);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).descending());
        return jobRepository.findByIsActiveTrue(pageable).map(this::mapToJobResponse);
    }

    // ─── READ ONE ─────────────────────────────────────────────────────────────

    @Cacheable(value = "job", key = "#id")
    public JobResponse getJobById(Long id) {
        Job job = jobRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Job", "id", id));
        if (!job.getIsActive()) {
            throw new ResourceNotFoundException("Job", "id", id);
        }
        return mapToJobResponse(job);
    }

    // ─── SEARCH (with caching) ────────────────────────────────────────────────

    @Cacheable(value = "jobSearch", key = "#keyword + #location + #company + #jobType + #page")
    public Page<JobResponse> searchJobs(String keyword, String location,
                                         String company, String jobType, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return jobRepository.searchJobs(keyword, location, company, jobType, pageable)
            .map(this::mapToJobResponse);
    }

    // ─── UPDATE ───────────────────────────────────────────────────────────────

    @Transactional
    @CacheEvict(value = {"jobs", "jobSearch", "job"}, allEntries = true)
    public JobResponse updateJob(Long jobId, JobRequest request, UserPrincipal currentUser) {
        Job job = jobRepository.findById(jobId)
            .orElseThrow(() -> new ResourceNotFoundException("Job", "id", jobId));

        if (!job.getPostedBy().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You can only update your own job postings");
        }

        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setCompany(request.getCompany());
        job.setLocation(request.getLocation());
        job.setJobType(request.getJobType());
        job.setSalaryMin(request.getSalaryMin());
        job.setSalaryMax(request.getSalaryMax());

        Job updated = jobRepository.save(job);
        log.info("Job updated: id={} by {}", jobId, currentUser.getEmail());
        return mapToJobResponse(updated);
    }

    // ─── DELETE (Soft Delete) ─────────────────────────────────────────────────

    @Transactional
    @CacheEvict(value = {"jobs", "jobSearch", "job"}, allEntries = true)
    public void deleteJob(Long jobId, UserPrincipal currentUser) {
        Job job = jobRepository.findById(jobId)
            .orElseThrow(() -> new ResourceNotFoundException("Job", "id", jobId));

        if (!job.getPostedBy().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You can only delete your own job postings");
        }

        job.setIsActive(false); // Soft delete — data is preserved
        jobRepository.save(job);
        log.info("Job soft-deleted: id={} by {}", jobId, currentUser.getEmail());
    }

    // ─── MY JOBS ──────────────────────────────────────────────────────────────

    public Page<JobResponse> getMyJobs(UserPrincipal currentUser, int page, int size) {
        User employer = userRepository.findById(currentUser.getId()).orElseThrow();
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return jobRepository.findByPostedByAndIsActiveTrue(employer, pageable)
            .map(this::mapToJobResponse);
    }

    // ─── MAPPER ───────────────────────────────────────────────────────────────

    public JobResponse mapToJobResponse(Job job) {
        return JobResponse.builder()
            .id(job.getId())
            .title(job.getTitle())
            .description(job.getDescription())
            .company(job.getCompany())
            .location(job.getLocation())
            .jobType(job.getJobType())
            .salaryMin(job.getSalaryMin())
            .salaryMax(job.getSalaryMax())
            .isActive(job.getIsActive())
            .createdAt(job.getCreatedAt())
            .postedById(job.getPostedBy().getId())
            .postedByName(job.getPostedBy().getName())
            .postedByEmail(job.getPostedBy().getEmail())
            .build();
    }
}
