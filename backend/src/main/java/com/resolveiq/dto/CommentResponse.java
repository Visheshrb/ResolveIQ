package com.resolveiq.dto;

import com.resolveiq.entity.Comment;

import java.time.Instant;

public record CommentResponse(
        Long id,
        String body,
        Long userId,
        String userName,
        String userRole,
        Instant createdAt
) {
    public static CommentResponse from(Comment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getBody(),
                comment.getUser().getId(),
                comment.getUser().getFullName(),
                comment.getUser().getRole().name(),
                comment.getCreatedAt()
        );
    }
}
