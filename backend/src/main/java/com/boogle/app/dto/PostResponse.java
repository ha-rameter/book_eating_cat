package com.boogle.app.dto;

import com.boogle.app.entity.Post;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class PostResponse {
    private Long id;
    private Long boardId;
    private String boardCode;
    private String boardName;
    private boolean notice;
    private String title;
    private String content;
    private String excerpt;
    private String category;
    private String imageUrl;
    private List<String> images = List.of();
    private Long memberId;
    private String memberName;
    private Long bookId;
    private String bookTitle;
    private String bookCoverUrl;
    private Integer likeCount;
    private boolean hidden;
    private boolean liked;
    private Integer commentCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public PostResponse(Post post, boolean withContent) {
        this.id = post.getId();
        this.boardId = post.getBoard().getId();
        this.boardCode = post.getBoard().getCode();
        this.boardName = post.getBoard().getName();
        this.notice = post.getNotice();
        this.title = post.getTitle();
        if (withContent) {
            this.content = post.getContents();
        } else {
            String text = post.getContents();
            this.excerpt = text.length() > 90 ? text.substring(0, 90) + "..." : text;
        }
        this.memberId = post.getMember().getId();
        this.category = post.getCategory();
        this.imageUrl = post.getImageUrl();
        this.memberName = post.getMember().getUsername();
        if (post.getBook() != null) {
            this.bookId = post.getBook().getId();
            this.bookTitle = post.getBook().getTitle();
            this.bookCoverUrl = post.getBook().getCoverUrl();
        }
        this.likeCount = post.getLikeCount();
        this.commentCount = post.getCommentCount();
        this.hidden = Boolean.TRUE.equals(post.getHidden());
        this.createdAt = post.getCreatedAt();
        this.updatedAt = post.getUpdatedAt();
    }
}
