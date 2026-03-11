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
public class ThreadResponse {
    private Long id;
    private String title;
    private String slug;
    private String content;
    private Boolean isPinned;
    private Boolean isLocked;
    private String authorUsername;
    private String authorDisplayName;
    private Long categoryId;
    private String categoryName;
    private String categorySlug;
    private Instant createdAt;
    private Instant updatedAt;
}
