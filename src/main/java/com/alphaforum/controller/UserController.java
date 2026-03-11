package com.alphaforum.controller;

import com.alphaforum.dto.PublicProfileResponse;
import com.alphaforum.dto.UpdateProfileRequest;
import com.alphaforum.dto.UserProfileResponse;
import com.alphaforum.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Users", description = "User profile endpoints")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "Get current user profile", description = "Returns the authenticated user's full profile including email")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public UserProfileResponse getCurrentUser(Authentication authentication) {
        return userService.getCurrentUserProfile(authentication.getName());
    }

    @PutMapping("/me")
    @Operation(summary = "Update current user profile", description = "Updates display name and avatar URL for the authenticated user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile updated successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public UserProfileResponse updateCurrentUser(@Valid @RequestBody UpdateProfileRequest request,
                                                  Authentication authentication) {
        return userService.updateCurrentUserProfile(request, authentication.getName());
    }

    @GetMapping("/{username}")
    @Operation(summary = "Get public profile", description = "Returns a user's public profile with activity counts (no email)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile found"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public PublicProfileResponse getPublicProfile(@PathVariable String username) {
        return userService.getPublicProfile(username);
    }
}
