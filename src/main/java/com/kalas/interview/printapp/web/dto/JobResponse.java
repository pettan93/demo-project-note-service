package com.kalas.interview.printapp.web.dto;

import com.kalas.interview.printapp.domain.JobStatus;

import java.time.OffsetDateTime;

public class JobResponse {

    private Long id;
    private Long userId;
    private Long printerId;
    private String title;
    private Integer pages;
    private JobStatus status;
    private OffsetDateTime createdAt;

    public JobResponse() {
    }

    public JobResponse(Long id, Long userId, Long printerId, String title, Integer pages, JobStatus status, OffsetDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.printerId = printerId;
        this.title = title;
        this.pages = pages;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getPrinterId() {
        return printerId;
    }

    public void setPrinterId(Long printerId) {
        this.printerId = printerId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getPages() {
        return pages;
    }

    public void setPages(Integer pages) {
        this.pages = pages;
    }

    public JobStatus getStatus() {
        return status;
    }

    public void setStatus(JobStatus status) {
        this.status = status;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
