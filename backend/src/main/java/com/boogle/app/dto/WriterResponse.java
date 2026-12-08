package com.boogle.app.dto;

import com.boogle.app.entity.Member;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class WriterResponse {
    private final Long id;
    private final String username;
    private final boolean admin;
    private final boolean deleted;
    private final long bookCount;
    private final long postCount;
    private final long followerCount;
    private final long followingCount;
    private final boolean following;
    private final boolean me;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private final LocalDateTime joinedAt;

    public WriterResponse(Member member, long bookCount, long postCount, long followerCount,
                          long followingCount, boolean following, boolean me) {
        this.id = member.getId();
        this.username = member.getUsername();
        this.admin = member.isAdmin();
        this.deleted = member.isDeleted();
        this.bookCount = bookCount;
        this.postCount = postCount;
        this.followerCount = followerCount;
        this.followingCount = followingCount;
        this.following = following;
        this.me = me;
        this.joinedAt = member.getCreatedAt();
    }
}
