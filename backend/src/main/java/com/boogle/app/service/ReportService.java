package com.boogle.app.service;

import com.boogle.app.dto.ReportRequest;
import com.boogle.app.dto.ReportSummaryResponse;
import com.boogle.app.entity.Member;
import com.boogle.app.entity.Post;
import com.boogle.app.entity.PostReport;
import com.boogle.app.exception.BadRequestException;
import com.boogle.app.exception.DuplicateException;
import com.boogle.app.exception.NotFoundException;
import com.boogle.app.repository.PostReportRepository;
import com.boogle.app.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportService {
    public static final int AUTO_HIDE_COUNT = 5;

    private static final Map<String, String> REASON_LABELS = new LinkedHashMap<>();

    static {
        REASON_LABELS.put("SPAM", "스팸, 홍보");
        REASON_LABELS.put("ABUSE", "욕설, 비하");
        REASON_LABELS.put("OBSCENE", "음란하거나 불쾌한 내용");
        REASON_LABELS.put("PRIVACY", "개인정보 노출");
        REASON_LABELS.put("ETC", "기타");
    }

    private final PostRepository postRepository;
    private final PostReportRepository postReportRepository;
    private final NotificationService notificationService;

    @Transactional
    public void report(Long postId, ReportRequest request, Member reporter) {
        Post post = getPost(postId);
        if (post.getMember().getId().equals(reporter.getId())) {
            throw new BadRequestException("내 이야기는 신고할 수 없어요.");
        }
        if (postReportRepository.existsByPostIdAndReporterId(postId, reporter.getId())) {
            throw new DuplicateException("이미 신고한 이야기예요.");
        }
        String detail = request.getDetail() == null || request.getDetail().isBlank() ? null : request.getDetail().trim();
        postReportRepository.save(new PostReport(post, reporter, request.getReason(), detail));

        long count = postReportRepository.countByPostId(postId);
        if (count >= AUTO_HIDE_COUNT && !post.getHidden()) {
            post.setHidden(true);
        }
        notificationService.sendToAdmins(reporter, "REPORT",
                "'" + NotificationService.shorten(post.getTitle()) + "' 이야기가 신고되었어요. (누적 " + count + "건)",
                "/mypage?tab=reports");
    }

    @Transactional(readOnly = true)
    public List<ReportSummaryResponse> findReports() {
        Map<Long, List<PostReport>> byPost = new LinkedHashMap<>();
        for (PostReport report : postReportRepository.findAllByOrderByCreatedAtDesc()) {
            byPost.computeIfAbsent(report.getPost().getId(), key -> new ArrayList<>()).add(report);
        }
        List<ReportSummaryResponse> result = new ArrayList<>();
        for (List<PostReport> reports : byPost.values()) {
            Post post = reports.get(0).getPost();
            Map<String, Integer> reasons = new LinkedHashMap<>();
            List<String> details = new ArrayList<>();
            for (PostReport report : reports) {
                String label = REASON_LABELS.getOrDefault(report.getReason(), "기타");
                reasons.merge(label, 1, Integer::sum);
                if (report.getDetail() != null && details.size() < 3) {
                    details.add(report.getDetail());
                }
            }
            result.add(new ReportSummaryResponse(post.getId(), post.getTitle(), post.getBoard().getName(),
                    post.getMember().getId(), post.getMember().getUsername(), post.getHidden(), reports.size(),
                    reasons, details, reports.get(0).getCreatedAt()));
        }
        return result;
    }

    @Transactional
    public void setHidden(Long postId, boolean hidden) {
        getPost(postId).setHidden(hidden);
    }

    @Transactional
    public void dismiss(Long postId) {
        Post post = getPost(postId);
        post.setHidden(false);
        postReportRepository.deleteByPostId(postId);
    }

    private Post getPost(Long postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new NotFoundException("이야기를 찾을 수 없어요."));
    }
}
