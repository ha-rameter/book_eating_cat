package com.boogle.app.service;

import com.boogle.app.dto.MyActivityResponse;
import com.boogle.app.exception.BadRequestException;
import com.boogle.app.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MyActivityService {

    private final BookLikeRepository bookLikeRepository;
    private final PostLikeRepository postLikeRepository;
    private final BookRatingRepository bookRatingRepository;
    private final BookReviewRepository bookReviewRepository;
    private final PostRepository postRepository;

    public List<MyActivityResponse> find(Long memberId, String type) {
        return switch (type) {
            case "liked-books" -> bookLikeRepository.findByMemberIdOrderByCreatedAtDesc(memberId).stream()
                    .map(l -> new MyActivityResponse("book", l.getBook().getId(),
                            l.getBook().getTitle(), l.getBook().getAuthor(), null, l.getCreatedAt()))
                    .toList();
            case "liked-posts" -> postLikeRepository.findByMemberIdOrderByCreatedAtDesc(memberId).stream()
                    .map(l -> new MyActivityResponse("post", l.getPost().getId(),
                            l.getPost().getTitle(), l.getPost().getBoard().getName(), null, l.getCreatedAt()))
                    .toList();
            case "ratings" -> bookRatingRepository.findByMemberIdOrderByCreatedAtDesc(memberId).stream()
                    .map(r -> new MyActivityResponse("book", r.getBook().getId(),
                            r.getBook().getTitle(), r.getBook().getAuthor(), r.getRating(), r.getCreatedAt()))
                    .toList();
            case "reviews" -> bookReviewRepository.findByMemberIdOrderByCreatedAtDesc(memberId).stream()
                    .map(r -> new MyActivityResponse("book", r.getBook().getId(),
                            r.getBook().getTitle(), r.getContent(), null, r.getCreatedAt()))
                    .toList();
            case "posts" -> postRepository.findByMemberIdOrderByCreatedAtDesc(memberId).stream()
                    .map(p -> new MyActivityResponse("post", p.getId(),
                            p.getTitle(), p.getBoard().getName(), null, p.getCreatedAt()))
                    .toList();
            default -> throw new BadRequestException("알 수 없는 활동 종류예요.");
        };
    }
}