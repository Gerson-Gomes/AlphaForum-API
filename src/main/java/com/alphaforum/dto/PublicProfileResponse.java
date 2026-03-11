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
public class PublicProfileResponse {
    private String username;
    private String displayName;
    private String avatarUrl;
    private Instant createdAt;
    private long threadCount;
    private long postCount;
}
