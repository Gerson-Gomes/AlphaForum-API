package com.alphaforum.controller;

import com.alphaforum.dto.PublicProfileResponse;
import com.alphaforum.dto.UpdateProfileRequest;
import com.alphaforum.dto.UserProfileResponse;
import com.alphaforum.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public UserProfileResponse getCurrentUser(Authentication authentication) {
        return userService.getCurrentUserProfile(authentication.getName());
    }

    @PutMapping("/me")
    public UserProfileResponse updateCurrentUser(@Valid @RequestBody UpdateProfileRequest request,
                                                  Authentication authentication) {
        return userService.updateCurrentUserProfile(request, authentication.getName());
    }

    @GetMapping("/{username}")
    public PublicProfileResponse getPublicProfile(@PathVariable String username) {
        return userService.getPublicProfile(username);
    }
}
