package com.kalas.interview.printapp.service;

import com.kalas.interview.printapp.domain.JobStatus;
import com.kalas.interview.printapp.domain.PrintJobEntity;
import com.kalas.interview.printapp.domain.PrinterEntity;
import com.kalas.interview.printapp.domain.UserEntity;
import com.kalas.interview.printapp.exception.BadRequestException;
import com.kalas.interview.printapp.exception.ResourceNotFoundException;
import com.kalas.interview.printapp.repository.PrintJobRepository;
import com.kalas.interview.printapp.repository.PrinterRepository;
import com.kalas.interview.printapp.repository.UserRepository;
import com.kalas.interview.printapp.tenant.TenantContext;
import com.kalas.interview.printapp.web.dto.CreateJobRequest;
import com.kalas.interview.printapp.web.dto.JobResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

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
     * @param includeDetails
     *         whether to include userDisplayName and printerName
     * @param sortBy
     *         optional sort field: createdAt, user, or printer
     * @param pageable
     *         pagination and sorting parameters
     * @return page of jobs matching the filters
     */
    public Page<JobResponse> listJobs(String status, Long userId, Long printerId, boolean includeDetails, String sortBy, Pageable pageable) {
        UUID tenantId = TenantContext.getTenantId();
        JobStatus jobStatus = parseStatus(status);

        boolean sortByRelatedEntity = "user".equals(sortBy) || "printer".equals(sortBy);
        boolean needsDetails = includeDetails || sortByRelatedEntity;

        Pageable dbPageable = sortByRelatedEntity
                ? PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("createdAt").descending())
                : pageable;

        Page<PrintJobEntity> jobs = printJobRepository.findByTenantIdWithFilters(
                tenantId, jobStatus, userId, printerId, dbPageable
        );

        List<JobResponse> responses = jobs.getContent().stream()
                .map(job -> needsDetails ? mapToResponseWithDetails(job, tenantId) : mapToResponse(job))
                .collect(Collectors.toList());

        sortIfNeeded(responses, sortBy);

        return new PageImpl<>(responses, pageable, jobs.getTotalElements());
    }

    private JobStatus parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return JobStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid status: " + status);
        }
    }

    private void sortIfNeeded(List<JobResponse> responses, String sortBy) {
        if ("user".equals(sortBy)) {
            responses.sort(Comparator.comparing(
                    JobResponse::getUserDisplayName,
                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));
        } else if ("printer".equals(sortBy)) {
            responses.sort(Comparator.comparing(
                    JobResponse::getPrinterName,
                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));
        }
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

    private JobResponse mapToResponseWithDetails(PrintJobEntity job, UUID tenantId) {
        String userDisplayName = null;
        String printerName = null;

        UserEntity user = userRepository.findByTenantIdAndId(tenantId, job.getUserId()).orElse(null);
        if (user != null) {
            userDisplayName = user.getDisplayName();
        }

        PrinterEntity printer = printerRepository.findByTenantIdAndId(tenantId, job.getPrinterId()).orElse(null);
        if (printer != null) {
            printerName = printer.getName();
        }

        return new JobResponse(
                job.getId(),
                job.getUserId(),
                job.getPrinterId(),
                job.getTitle(),
                job.getPages(),
                job.getStatus(),
                job.getCreatedAt(),
                userDisplayName,
                printerName
        );
    }
}
