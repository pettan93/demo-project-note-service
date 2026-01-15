package com.kalas.interview.printapp.service;

import com.kalas.interview.printapp.domain.JobStatus;
import com.kalas.interview.printapp.domain.PrintJobEntity;
import com.kalas.interview.printapp.exception.BadRequestException;
import com.kalas.interview.printapp.exception.ResourceNotFoundException;
import com.kalas.interview.printapp.repository.PrintJobRepository;
import com.kalas.interview.printapp.repository.PrinterRepository;
import com.kalas.interview.printapp.repository.UserRepository;
import com.kalas.interview.printapp.tenant.TenantContext;
import com.kalas.interview.printapp.web.dto.CreateJobRequest;
import com.kalas.interview.printapp.web.dto.JobResponse;
import com.kalas.interview.printapp.web.error.ApiExceptionHandler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class JobService {

    private static final Logger logger = LoggerFactory.getLogger(JobService.class);

    private final PrintJobRepository printJobRepository;
    private final UserRepository userRepository;
    private final PrinterRepository printerRepository;

    public JobService(PrintJobRepository printJobRepository, UserRepository userRepository, PrinterRepository printerRepository) {
        this.printJobRepository = printJobRepository;
        this.userRepository = userRepository;
        this.printerRepository = printerRepository;
    }

    /**
     * Creates a new print job for the current tenant.
     *
     * @param request
     *         the job creation request with userId, printerId, title, and pages
     * @return the created job with assigned ID and status QUEUED
     * @throws BadRequestException
     *         if user or printer doesn't exist for current tenant
     */
    public JobResponse createJob(CreateJobRequest request) {
        UUID tenantId = TenantContext.getTenantId();

        userRepository.findByTenantIdAndId(tenantId, request.getUserId())
                .orElseThrow(() -> new BadRequestException("User not found"));

        printerRepository.findByTenantIdAndId(tenantId, request.getPrinterId())
                .orElseThrow(() -> new BadRequestException("Printer not found"));

        PrintJobEntity job = new PrintJobEntity();
        job.setTenantId(tenantId);
        job.setUserId(request.getUserId());
        job.setPrinterId(request.getPrinterId());
        job.setTitle(request.getTitle());
        job.setPages(request.getPages());
        job.setStatus(JobStatus.QUEUED);
        job.setCreatedAt(OffsetDateTime.now());

        PrintJobEntity saved = printJobRepository.save(job);
        return mapToResponse(saved);
    }

    /**
     * Retrieves a paginated list of print jobs for the current tenant.
     *
     * @param status
     *         optional filter by job status
     * @param userId
     *         optional filter by user ID
     * @param printerId
     *         optional filter by printer ID
     * @param pageable
     *         pagination and sorting parameters
     * @return page of jobs matching the filters
     */
    public Page<JobResponse> listJobs(String status, Long userId, Long printerId, Pageable pageable) {
        UUID tenantId = TenantContext.getTenantId();

        JobStatus jobStatus = null;
        if (status != null && !status.isBlank()) {
            try {
                jobStatus = JobStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Invalid status: " + status);
            }
        }

        Page<PrintJobEntity> jobs = printJobRepository.findByTenantIdWithFilters(
                tenantId, jobStatus, userId, printerId, pageable
        );

        return jobs.map(this::mapToResponse);
    }

    /**
     * Retrieves a single print job by ID, ensuring tenant isolation.
     *
     * @param id
     *         the job ID
     * @return the job if found for current tenant
     * @throws ResourceNotFoundException
     *         if job doesn't exist or belongs to different tenant
     */
    public JobResponse getJobById(Long id) {
        UUID tenantId = TenantContext.getTenantId();

        PrintJobEntity job = printJobRepository.findByTenantIdAndId(tenantId, id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        return mapToResponse(job);
    }

    /**
     * Processes a print job asynchronously.
     *
     * @param id
     *         the job ID
     * @throws ResourceNotFoundException
     *         if job doesn't exist
     */
    public void processJob(Long id) {
        // Start background processing
        new Thread(() -> {
            try {
                logger.info("Processing Job {} - Start", id);

                Thread.sleep(2000);

                UUID tenantId = TenantContext.getTenantId();

                PrintJobEntity job = printJobRepository.findByTenantIdAndId(tenantId, id)
                        .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
                job.setStatus(JobStatus.COMPLETED);
                printJobRepository.save(job);

                logger.info("Processing Job {} - Done", id);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.warn("Processing Job {} - Interrupted", id);
            } catch (ResourceNotFoundException e) {
                logger.error("Processing Job {} - Job not found: {}", id, e.getMessage());
            }
        }).start();
    }

    private JobResponse mapToResponse(PrintJobEntity job) {
        return new JobResponse(
                job.getId(),
                job.getUserId(),
                job.getPrinterId(),
                job.getTitle(),
                job.getPages(),
                job.getStatus(),
                job.getCreatedAt()
        );
    }
}
