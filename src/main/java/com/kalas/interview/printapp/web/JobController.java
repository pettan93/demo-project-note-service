package com.kalas.interview.printapp.web;

import com.kalas.interview.printapp.service.JobService;
import com.kalas.interview.printapp.web.dto.CreateJobRequest;
import com.kalas.interview.printapp.web.dto.JobResponse;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @PostMapping
    public ResponseEntity<JobResponse> createJob(@Valid @RequestBody CreateJobRequest request) {
        JobResponse response = jobService.createJob(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<JobResponse>> listJobs(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long printerId,
            Pageable pageable
    ) {
        Page<JobResponse> jobs = jobService.listJobs(status, userId, printerId, pageable);
        return ResponseEntity.ok(jobs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobResponse> getJob(@PathVariable Long id) {
        JobResponse response = jobService.getJobById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/title")
    public ResponseEntity<JobResponse> updateJobTitle(@PathVariable Long id, @RequestBody JobResponse request) {
        JobResponse response = jobService.updateJobTitle(id, request);
        return ResponseEntity.ok(response);
    }
}
