package com.alphaforum.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PostResponse {
    private Long id;
    private String content;
    private String authorUsername;
    private String authorDisplayName;
    private Long threadId;
    private Long parentPostId;
    private Instant createdAt;
    private Instant updatedAt;
}
