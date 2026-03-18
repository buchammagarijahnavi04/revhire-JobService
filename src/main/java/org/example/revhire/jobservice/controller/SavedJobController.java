package org.example.revhire.jobservice.controller;

import org.example.revhire.jobservice.dto.response.JobResponse;
import org.example.revhire.jobservice.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/saved-jobs")
@RequiredArgsConstructor
@Tag(name = "Saved Jobs", description = "Save/unsave jobs for job seekers")
public class SavedJobController {

    private final JobService jobService;

    @PostMapping("/{jobId}")
    @Operation(summary = "Save a job")
    public ResponseEntity<Void> saveJob(
        @RequestHeader("X-User-Id") Long userId,
        @PathVariable("jobId") Long jobId
    ) {
        jobService.saveJob(userId, jobId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{jobId}")
    @Operation(summary = "Unsave a job")
    public ResponseEntity<Void> unsaveJob(
        @RequestHeader("X-User-Id") Long userId,
        @PathVariable("jobId") Long jobId
    ) {
        jobService.unsaveJob(userId, jobId);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    @Operation(summary = "Get all saved jobs for current user")
    public ResponseEntity<List<JobResponse>> getSavedJobs(
        @RequestHeader("X-User-Id") Long userId
    ) {
        return ResponseEntity.ok(jobService.getSavedJobs(userId));
    }
}

