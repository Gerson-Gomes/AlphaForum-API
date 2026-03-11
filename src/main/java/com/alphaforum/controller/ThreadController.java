package com.alphaforum.controller;

import com.alphaforum.dto.CreateThreadRequest;
import com.alphaforum.dto.ThreadResponse;
import com.alphaforum.dto.ThreadSummaryResponse;
import com.alphaforum.dto.UpdateThreadRequest;
import com.alphaforum.service.ThreadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/threads")
@RequiredArgsConstructor
@Tag(name = "Threads", description = "Discussion thread management endpoints")
public class ThreadController {

    private final ThreadService threadService;

    @GetMapping("/category/{categorySlug}")
    @Operation(summary = "List threads by category", description = "Returns paginated threads in a category, pinned threads first")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Threads retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Category not found")
    })
    public Page<ThreadSummaryResponse> getThreadsByCategory(
            @PathVariable String categorySlug,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100));
        return threadService.getThreadsByCategory(categorySlug, pageable);
    }

    @GetMapping("/{slug}")
    @Operation(summary = "Get thread by slug", description = "Returns a single thread with author and category info")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Thread found"),
            @ApiResponse(responseCode = "404", description = "Thread not found")
    })
    public ThreadResponse getThreadBySlug(@PathVariable String slug) {
        return threadService.getThreadBySlug(slug);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a thread", description = "Creates a new discussion thread (authenticated users)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Thread created successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public ThreadResponse createThread(@Valid @RequestBody CreateThreadRequest request,
                                       Authentication authentication) {
        return threadService.createThread(request, authentication.getName());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a thread", description = "Updates thread title and content (author only)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Thread updated successfully"),
            @ApiResponse(responseCode = "403", description = "Not the thread author"),
            @ApiResponse(responseCode = "404", description = "Thread not found")
    })
    public ThreadResponse updateThread(@PathVariable Long id,
                                       @Valid @RequestBody UpdateThreadRequest request,
                                       Authentication authentication) {
        return threadService.updateThread(id, request, authentication.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a thread", description = "Deletes a thread and its posts (author, moderator, or admin)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Thread deleted successfully"),
            @ApiResponse(responseCode = "403", description = "Insufficient permissions"),
            @ApiResponse(responseCode = "404", description = "Thread not found")
    })
    public void deleteThread(@PathVariable Long id, Authentication authentication) {
        threadService.deleteThread(id, authentication.getName());
    }

    @PatchMapping("/{id}/pin")
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    @Operation(summary = "Toggle thread pin", description = "Pins or unpins a thread (moderator or admin)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pin status toggled"),
            @ApiResponse(responseCode = "403", description = "Insufficient permissions"),
            @ApiResponse(responseCode = "404", description = "Thread not found")
    })
    public ThreadResponse togglePin(@PathVariable Long id) {
        return threadService.togglePin(id);
    }

    @PatchMapping("/{id}/lock")
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    @Operation(summary = "Toggle thread lock", description = "Locks or unlocks a thread (moderator or admin)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lock status toggled"),
            @ApiResponse(responseCode = "403", description = "Insufficient permissions"),
            @ApiResponse(responseCode = "404", description = "Thread not found")
    })
    public ThreadResponse toggleLock(@PathVariable Long id) {
        return threadService.toggleLock(id);
    }
}
