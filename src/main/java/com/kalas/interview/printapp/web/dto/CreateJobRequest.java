package com.kalas.interview.printapp.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateJobRequest {

    @NotNull(message = "userId is required")
    private Long userId;

    @NotNull(message = "printerId is required")
    private Long printerId;

    @NotBlank(message = "title is required")
    private String title;

    @NotNull(message = "pages is required")
    @Min(value = 1, message = "pages must be at least 1")
    private Integer pages;

    public CreateJobRequest() {
    }

    public CreateJobRequest(Long userId, Long printerId, String title, Integer pages) {
        this.userId = userId;
        this.printerId = printerId;
        this.title = title;
        this.pages = pages;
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
}
