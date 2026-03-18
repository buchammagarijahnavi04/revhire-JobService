package org.example.revhire.jobservice.controller;

import org.example.revhire.jobservice.dto.request.JobPostRequest;
import org.example.revhire.jobservice.dto.response.JobResponse;
import org.example.revhire.jobservice.dto.response.ApiResponse;
import org.example.revhire.jobservice.enums.JobStatus;
import org.example.revhire.jobservice.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.example.revhire.jobservice.enums.JobType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Arrays;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
@Tag(name = "Jobs", description = "Job posting and search APIs")
public class JobController {

    private final JobService jobService;

    @PostMapping
    @Operation(summary = "Post a new job (Employer only)")
    public ResponseEntity<JobResponse> createJob(
        @RequestHeader("X-User-Id") Long employerId,
        @RequestHeader("X-User-Email") String employerEmail,
        @RequestHeader(value = "X-Company-Name", required = false) String companyName,
        @RequestHeader(value = "X-Company-Logo-Url", required = false) String companyLogoUrl,
        @Valid @RequestBody JobPostRequest request
    ) {
        JobResponse response = jobService.createJob(employerId, employerEmail, companyName, companyLogoUrl, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Search and list jobs with filters")
    public ResponseEntity<ApiResponse<List<JobResponse>>> searchJobs(
        @RequestParam(name = "keyword", required = false) String keyword,
        @RequestParam(name = "location", required = false) String location,
        @RequestParam(name = "jobType", required = false) String jobType,
        @RequestParam(name = "minSalary", required = false) Integer minSalary,
        @RequestParam(name = "maxSalary", required = false) Integer maxSalary,
        @RequestParam(name = "experience", required = false) Integer experience,
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "50") int size,
        @RequestHeader(value = "X-User-Id", required = false) Long currentUserId
    ) {
        Page<JobResponse> result = jobService.searchJobs(keyword, location, jobType, minSalary, maxSalary, experience, page, size, currentUserId);
        return ResponseEntity.ok(ApiResponse.success("Success", result.getContent()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get job by ID")
    public ResponseEntity<JobResponse> getJobById(
        @PathVariable("id") Long id,
        @RequestHeader(value = "X-User-Id", required = false) Long currentUserId
    ) {
        return ResponseEntity.ok(jobService.getJobById(id, currentUserId));
    }

    @GetMapping("/employer")
    @Operation(summary = "Get all jobs posted by the current employer")
    public ResponseEntity<List<JobResponse>> getEmployerJobs(
        @RequestHeader("X-User-Id") Long employerId
    ) {
        return ResponseEntity.ok(jobService.getEmployerJobs(employerId));
    }

    @GetMapping("/employer/{id}")
    @Operation(summary = "Compatibility endpoint for employer jobs by id")
    public ResponseEntity<ApiResponse<List<JobResponse>>> getEmployerJobsById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(ApiResponse.success("Success", jobService.getEmployerJobs(id)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a job")
    public ResponseEntity<JobResponse> updateJob(
        @PathVariable("id") Long id,
        @RequestHeader("X-User-Id") Long employerId,
        @Valid @RequestBody JobPostRequest request
    ) {
        return ResponseEntity.ok(jobService.updateJob(id, employerId, request));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update job status (open/close/pause)")
    public ResponseEntity<Void> updateJobStatus(
        @PathVariable("id") Long id,
        @RequestHeader("X-User-Id") Long employerId,
        @RequestBody Map<String, String> body
    ) {
        jobService.updateJobStatus(id, employerId, JobStatus.valueOf(body.get("status")));
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/increment-view")
    @Operation(summary = "Increment view count")
    public ResponseEntity<ApiResponse<Void>> incrementView(@PathVariable("id") Long id) {
        jobService.incrementViewCount(id);
        return ResponseEntity.ok(ApiResponse.success("View count incremented", null));
    }

    @PostMapping("/{id}/increment-applicant")
    @Operation(summary = "Increment applicant count (internal use from Application Service)")
    public ResponseEntity<Void> incrementApplicant(@PathVariable("id") Long id) {
        jobService.incrementApplicantCount(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/employer/stats")
    @Operation(summary = "Get employer dashboard statistics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getEmployerStats(
        @RequestHeader("X-User-Id") Long employerId
    ) {
        return ResponseEntity.ok(ApiResponse.success("Employer stats", jobService.getEmployerStats(employerId)));
    }

    @GetMapping("/search")
    @Operation(summary = "Search jobs with keyword, location and type")
    public ResponseEntity<ApiResponse<List<JobResponse>>> searchJobs(
        @RequestParam(name = "keyword", required = false) String keyword,
        @RequestParam(name = "location", required = false) String location,
        @RequestParam(name = "jobType", required = false) JobType jobType,
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "50") int size
    ) {
        String type = (jobType != null) ? jobType.name() : null;
        Page<JobResponse> result = jobService.searchJobs(keyword, location, type, null, null, null, page, size, null);
        return ResponseEntity.ok(ApiResponse.success("Search results", result.getContent()));
    }

    @GetMapping("/recent")
    @Operation(summary = "Get recently posted jobs")
    public ResponseEntity<ApiResponse<List<JobResponse>>> getRecentJobs() {
        return ResponseEntity.ok(ApiResponse.success("Recent jobs", jobService.getRecentJobs()));
    }

    @GetMapping("/trending")
    @Operation(summary = "Get trending jobs by view count")
    public ResponseEntity<ApiResponse<List<JobResponse>>> getTrendingJobs() {
        return ResponseEntity.ok(ApiResponse.success("Trending jobs", jobService.getTrendingJobs()));
    }

    @GetMapping("/locations")
    @Operation(summary = "Get all job locations")
    public ResponseEntity<ApiResponse<List<String>>> getLocations() {
        return ResponseEntity.ok(ApiResponse.success("Success", jobService.getAllLocations()));
    }

    @GetMapping("/skills")
    @Operation(summary = "Get all required skills")
    public ResponseEntity<ApiResponse<List<String>>> getSkills() {
        return ResponseEntity.ok(ApiResponse.success("Success", jobService.getAllSkills()));
    }

    @GetMapping("/types")
    @Operation(summary = "Get supported job types")
    public ResponseEntity<ApiResponse<List<String>>> getJobTypes() {
        List<String> types = Arrays.stream(JobType.values())
            .map(Enum::name)
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success("Success", types));
    }

    @GetMapping("/count")
    @Operation(summary = "Get total jobs count")
    public ResponseEntity<ApiResponse<Long>> getJobCount() {
        return ResponseEntity.ok(ApiResponse.success("Success", jobService.getTotalCount()));
    }

    @GetMapping("/count/active")
    @Operation(summary = "Get active jobs count")
    public ResponseEntity<ApiResponse<Long>> getActiveJobCount() {
        return ResponseEntity.ok(ApiResponse.success("Success", jobService.getActiveCount()));
    }

    @GetMapping("/{id}/application-count")
    @Operation(summary = "Get applicant count for a job")
    public ResponseEntity<ApiResponse<Long>> getApplicationCount(@PathVariable("id") Long id) {
        return ResponseEntity.ok(ApiResponse.success("Success", jobService.getApplicationCount(id)));
    }
}

