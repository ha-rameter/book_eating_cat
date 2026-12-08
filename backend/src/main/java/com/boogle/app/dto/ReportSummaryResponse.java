package com.boogle.app.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Getter
public class ReportSummaryResponse {
    private final Long postId;
    private final String title;
    private final String boardName;
    private final Long authorId;
    private final String authorName;
    private final boolean hidden;
    private final int reportCount;
    private final Map<String, Integer> reasons;
    private final List<String> details;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private final LocalDateTime lastReportedAt;

    public ReportSummaryResponse(Long postId, String title, String boardName, Long authorId, String authorName,
                                 boolean hidden, int reportCount, Map<String, Integer> reasons,
                                 List<String> details, LocalDateTime lastReportedAt) {
        this.postId = postId;
        this.title = title;
        this.boardName = boardName;
        this.authorId = authorId;
        this.authorName = authorName;
        this.hidden = hidden;
        this.reportCount = reportCount;
        this.reasons = reasons;
        this.details = details;
        this.lastReportedAt = lastReportedAt;
    }
}
