package com.jobportal.service;

import com.jobportal.dto.request.JobRequest;
import com.jobportal.dto.response.JobResponse;
import com.jobportal.entity.*;
import com.jobportal.exception.BadRequestException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.exception.UnauthorizedException;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.UserRepository;
import com.jobportal.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @Mock private JobRepository jobRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks private JobService jobService;

    private User employer;
    private UserPrincipal employerPrincipal;
    private JobRequest jobRequest;
    private Job savedJob;

    @BeforeEach
    void setUp() {
        employer = User.builder().id(1L).name("Employer").email("employer@test.com")
            .role(Role.EMPLOYER).isActive(true).build();

        employerPrincipal = new UserPrincipal(1L, "Employer", "employer@test.com", "pass",
            List.of(new SimpleGrantedAuthority("ROLE_EMPLOYER")));

        jobRequest = new JobRequest();
        jobRequest.setTitle("Java Developer");
        jobRequest.setDescription("Looking for Java dev");
        jobRequest.setCompany("Tech Corp");
        jobRequest.setLocation("Bangalore");
        jobRequest.setJobType(JobType.FULL_TIME);
        jobRequest.setSalaryMin(new BigDecimal("50000"));
        jobRequest.setSalaryMax(new BigDecimal("100000"));

        savedJob = Job.builder().id(1L).title("Java Developer").description("Looking for Java dev")
            .company("Tech Corp").location("Bangalore").jobType(JobType.FULL_TIME)
            .salaryMin(new BigDecimal("50000")).salaryMax(new BigDecimal("100000"))
            .postedBy(employer).isActive(true).build();
    }

    @Test
    void createJob_WithValidData_ShouldSucceed() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(employer));
        when(jobRepository.save(any())).thenReturn(savedJob);

        JobResponse response = jobService.createJob(jobRequest, employerPrincipal);

        assertThat(response.getTitle()).isEqualTo("Java Developer");
        verify(jobRepository).save(any(Job.class));
    }

    @Test
    void createJob_InvalidSalaryRange_ShouldThrow() {
        jobRequest.setSalaryMin(new BigDecimal("100000"));
        jobRequest.setSalaryMax(new BigDecimal("50000"));

        assertThatThrownBy(() -> jobService.createJob(jobRequest, employerPrincipal))
            .isInstanceOf(BadRequestException.class);
    }

    @Test
    void getJobById_Valid_ShouldReturn() {
        when(jobRepository.findById(1L)).thenReturn(Optional.of(savedJob));
        JobResponse response = jobService.getJobById(1L);
        assertThat(response.getId()).isEqualTo(1L);
    }

    @Test
    void getJobById_NotFound_ShouldThrow() {
        when(jobRepository.findById(999L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> jobService.getJobById(999L))
            .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteJob_ByOwner_ShouldSoftDelete() {
        when(jobRepository.findById(1L)).thenReturn(Optional.of(savedJob));
        when(jobRepository.save(any())).thenReturn(savedJob);

        jobService.deleteJob(1L, employerPrincipal);

        verify(jobRepository).save(argThat(job -> !job.getIsActive()));
    }

    @Test
    void deleteJob_ByNonOwner_ShouldThrow() {
        UserPrincipal other = new UserPrincipal(99L, "Other", "other@test.com", "pass",
            List.of(new SimpleGrantedAuthority("ROLE_EMPLOYER")));
        when(jobRepository.findById(1L)).thenReturn(Optional.of(savedJob));

        assertThatThrownBy(() -> jobService.deleteJob(1L, other))
            .isInstanceOf(UnauthorizedException.class);
    }
}
