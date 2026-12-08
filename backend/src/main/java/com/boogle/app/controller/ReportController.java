package com.boogle.app.controller;

import com.boogle.app.dto.ReportRequest;
import com.boogle.app.dto.ReportSummaryResponse;
import com.boogle.app.exception.BadRequestException;
import com.boogle.app.service.AuthService;
import com.boogle.app.service.ReportService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ReportController {
    private final ReportService reportService;
    private final AuthService authService;

    @PostMapping("/posts/{id}/reports")
    @ResponseStatus(HttpStatus.CREATED)
    public void report(@PathVariable Long id, @Valid @RequestBody ReportRequest request, HttpSession session) {
        reportService.report(id, request, authService.requireLogin(session));
    }

    @GetMapping("/reports")
    public List<ReportSummaryResponse> getReports(HttpSession session) {
        authService.requireAdmin(session);
        return reportService.findReports();
    }

    @PatchMapping("/reports/{postId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void setHidden(@PathVariable Long postId, @RequestBody Map<String, Boolean> body, HttpSession session) {
        authService.requireAdmin(session);
        Boolean hidden = body.get("hidden");
        if (hidden == null) {
            throw new BadRequestException("숨김 여부를 보내 주세요.");
        }
        reportService.setHidden(postId, hidden);
    }

    @DeleteMapping("/reports/{postId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void dismiss(@PathVariable Long postId, HttpSession session) {
        authService.requireAdmin(session);
        reportService.dismiss(postId);
    }
}
