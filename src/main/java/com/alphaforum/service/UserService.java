package com.alphaforum.service;

import com.alphaforum.dto.PublicProfileResponse;
import com.alphaforum.dto.UpdateProfileRequest;
import com.alphaforum.dto.UserProfileResponse;
import com.alphaforum.entity.User;
import com.alphaforum.exception.ResourceNotFoundException;
import com.alphaforum.repository.PostRepository;
import com.alphaforum.repository.ThreadRepository;
import com.alphaforum.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final ThreadRepository threadRepository;
    private final PostRepository postRepository;

    public UserProfileResponse getCurrentUserProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
        return toProfileResponse(user);
    }

    public UserProfileResponse updateCurrentUserProfile(UpdateProfileRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        if (request.getDisplayName() != null) {
            user.setDisplayName(request.getDisplayName());
        }
        if (request.getAvatarUrl() != null) {
            user.setAvatarUrl(request.getAvatarUrl());
        }

        user = userRepository.save(user);
        return toProfileResponse(user);
    }

    public PublicProfileResponse getPublicProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        long threadCount = threadRepository.countByAuthorId(user.getId());
        long postCount = postRepository.countByAuthorId(user.getId());

        return new PublicProfileResponse(
                user.getUsername(),
                user.getDisplayName(),
                user.getAvatarUrl(),
                user.getCreatedAt(),
                threadCount,
                postCount
        );
    }

    private UserProfileResponse toProfileResponse(User user) {
        return new UserProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getDisplayName(),
                user.getAvatarUrl(),
                user.getRole().name(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
