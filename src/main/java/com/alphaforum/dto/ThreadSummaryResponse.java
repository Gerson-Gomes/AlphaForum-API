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
public class ThreadSummaryResponse {
    private Long id;
    private String title;
    private String slug;
    private Boolean isPinned;
    private Boolean isLocked;
    private String authorUsername;
    private String authorDisplayName;
    private Instant createdAt;
    private Instant updatedAt;
}
