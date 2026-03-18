package org.example.revhire.jobservice.service;

import org.example.revhire.jobservice.dto.request.JobPostRequest;
import org.example.revhire.jobservice.dto.response.JobResponse;
import org.example.revhire.jobservice.enums.JobStatus;
import org.example.revhire.jobservice.exception.BadRequestException;
import org.example.revhire.jobservice.exception.ResourceNotFoundException;
import org.example.revhire.jobservice.model.Job;
import org.example.revhire.jobservice.model.SavedJob;
import org.example.revhire.jobservice.repository.JobRepository;
import org.example.revhire.jobservice.repository.SavedJobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobService {

    private final JobRepository jobRepository;
    private final SavedJobRepository savedJobRepository;

    @Transactional
    public JobResponse createJob(Long employerId, String employerName, String companyName, String companyLogoUrl, JobPostRequest request) {
        Job job = Job.builder()
            .employerId(employerId)
            .employerName(employerName)
            .companyName(companyName)
            .companyLogoUrl(companyLogoUrl)
            .title(request.getTitle())
            .description(request.getDescription())
            .requirements(request.getRequirements())
            .requiredEducationLevel(request.getRequiredEducationLevel())
            .skillsRequired(request.getSkillsRequired())
            .location(request.getLocation())
            .isRemote(request.getIsRemote())
            .salaryMin(request.getSalaryMin())
            .salaryMax(request.getSalaryMax())
            .jobType(request.getJobType())
            .experienceYears(request.getExperienceYears())
            .maxExperienceYears(request.getMaxExperienceYears())
            .openings(request.getOpenings())
            .deadline(request.getDeadline())
            .skills(request.getSkills() != null ? request.getSkills() : List.of())
            .status(JobStatus.OPEN)
            .applicantCount(0)
            .viewCount(0)
            .build();

        job = jobRepository.save(job);
        log.info("Job created: {} by employer {}", job.getId(), employerId);
        return toResponse(job, null);
    }

    public Page<JobResponse> searchJobs(String keyword, String location, String jobType,
                                         Integer minSalary, Integer maxSalary, Integer experience,
                                         int page, int size, Long currentUserId) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Job> jobs = jobRepository.searchJobs(keyword, location, jobType, minSalary, maxSalary, experience, pageable);

        return jobs.map(job -> {
            boolean isSaved = currentUserId != null && savedJobRepository.existsByUserIdAndJobId(currentUserId, job.getId());
            return toResponse(job, isSaved);
        });
    }

    public JobResponse getJobById(Long id, Long currentUserId) {
        Job job = jobRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + id));
        job.setViewCount(job.getViewCount() + 1);
        jobRepository.save(job);

        boolean isSaved = currentUserId != null && savedJobRepository.existsByUserIdAndJobId(currentUserId, id);
        return toResponse(job, isSaved);
    }

    public List<JobResponse> getEmployerJobs(Long employerId) {
        return jobRepository.findByEmployerIdOrderByCreatedAtDesc(employerId).stream()
            .map(job -> toResponse(job, null))
            .collect(Collectors.toList());
    }

    @Transactional
    public JobResponse updateJob(Long jobId, Long employerId, JobPostRequest request) {
        Job job = jobRepository.findById(jobId)
            .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));

        if (!job.getEmployerId().equals(employerId)) {
            throw new BadRequestException("You are not authorized to update this job");
        }

        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setRequirements(request.getRequirements());
        job.setLocation(request.getLocation());
        job.setIsRemote(request.getIsRemote());
        job.setSalaryMin(request.getSalaryMin());
        job.setSalaryMax(request.getSalaryMax());
        job.setJobType(request.getJobType());
        job.setExperienceYears(request.getExperienceYears());
        job.setDeadline(request.getDeadline());
        if (request.getSkills() != null) job.setSkills(request.getSkills());

        job = jobRepository.save(job);
        return toResponse(job, null);
    }

    @Transactional
    public void updateJobStatus(Long jobId, Long employerId, JobStatus status) {
        Job job = jobRepository.findById(jobId)
            .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        if (!job.getEmployerId().equals(employerId)) {
            throw new BadRequestException("Unauthorized");
        }
        job.setStatus(status);
        jobRepository.save(job);
    }

    @Transactional
    public void incrementApplicantCount(Long jobId) {
        Job job = jobRepository.findById(jobId)
            .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        job.setApplicantCount(job.getApplicantCount() + 1);
        jobRepository.save(job);
    }

    // Saved Jobs
    @Transactional
    public void saveJob(Long userId, Long jobId) {
        if (!jobRepository.existsById(jobId)) {
            throw new ResourceNotFoundException("Job not found");
        }
        if (savedJobRepository.existsByUserIdAndJobId(userId, jobId)) {
            throw new BadRequestException("Job already saved");
        }
        savedJobRepository.save(SavedJob.builder().userId(userId).jobId(jobId).build());
    }

    @Transactional
    public void unsaveJob(Long userId, Long jobId) {
        savedJobRepository.deleteByUserIdAndJobId(userId, jobId);
    }

    public List<JobResponse> getSavedJobs(Long userId) {
        return savedJobRepository.findByUserId(userId).stream()
            .map(saved -> jobRepository.findById(saved.getJobId())
                .map(job -> toResponse(job, true))
                .orElse(null))
            .filter(j -> j != null)
            .collect(Collectors.toList());
    }

    // Statistics
    public Map<String, Object> getEmployerStats(Long employerId) {
        long totalJobs = jobRepository.countByEmployerId(employerId);
        long openJobs = jobRepository.countByEmployerIdAndStatus(employerId, JobStatus.OPEN);
        long closedJobs = jobRepository.countByEmployerIdAndStatus(employerId, JobStatus.CLOSED);

        return Map.of(
            "totalJobs", totalJobs,
            "openJobs", openJobs,
            "closedJobs", closedJobs,
            "pausedJobs", totalJobs - openJobs - closedJobs
        );
    }

    public List<String> getAllLocations() {
        return jobRepository.findAll().stream()
            .map(Job::getLocation)
            .filter(l -> l != null && !l.isEmpty())
            .distinct()
            .collect(Collectors.toList());
    }

    public List<String> getAllSkills() {
        return jobRepository.findAll().stream()
            .flatMap(j -> j.getSkills().stream())
            .distinct()
            .collect(Collectors.toList());
    }

    public List<JobResponse> getRecentJobs() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("createdAt").descending());
        return jobRepository.findByStatus(JobStatus.OPEN, pageable).stream()
            .map(j -> toResponse(j, null))
            .collect(Collectors.toList());
    }

    public List<JobResponse> getTrendingJobs() {
        Pageable pageable = PageRequest.of(0, 5, Sort.by("viewCount").descending());
        return jobRepository.findByStatus(JobStatus.OPEN, pageable).stream()
            .map(j -> toResponse(j, null))
            .collect(Collectors.toList());
    }

    public long getTotalCount() {
        return jobRepository.count();
    }

    public long getActiveCount() {
        return jobRepository.findAll().stream()
            .filter(job -> job.getStatus() == JobStatus.OPEN)
            .count();
    }

    public long getApplicationCount(Long jobId) {
        Job job = jobRepository.findById(jobId)
            .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));
        return job.getApplicantCount() != null ? job.getApplicantCount() : 0L;
    }

    @Transactional
    public void incrementViewCount(Long jobId) {
        Job job = jobRepository.findById(jobId)
            .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));
        job.setViewCount(job.getViewCount() + 1);
        jobRepository.save(job);
    }

    private JobResponse toResponse(Job job, Boolean isSaved) {
        return JobResponse.builder()
            .id(job.getId())
            .employerId(job.getEmployerId())
            .employerName(job.getEmployerName())
            .companyName(job.getCompanyName())
            .companyLogoUrl(job.getCompanyLogoUrl())
            .title(job.getTitle())
            .description(job.getDescription())
            .requirements(job.getRequirements())
            .requiredEducationLevel(job.getRequiredEducationLevel())
            .skillsRequired(job.getSkillsRequired())
            .location(job.getLocation())
            .isRemote(job.getIsRemote())
            .salaryMin(job.getSalaryMin())
            .salaryMax(job.getSalaryMax())
            .jobType(job.getJobType())
            .experienceYears(job.getExperienceYears())
            .maxExperienceYears(job.getMaxExperienceYears())
            .openings(job.getOpenings())
            .applicantCount(job.getApplicantCount())
            .viewCount(job.getViewCount())
            .deadline(job.getDeadline())
            .status(job.getStatus())
            .skills(job.getSkills())
            .createdAt(job.getCreatedAt())
            .isSaved(Boolean.TRUE.equals(isSaved))
            .build();
    }
}
