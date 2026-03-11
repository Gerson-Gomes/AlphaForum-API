package com.alphaforum.controller;

import com.alphaforum.dto.CreateThreadRequest;
import com.alphaforum.dto.ThreadResponse;
import com.alphaforum.dto.ThreadSummaryResponse;
import com.alphaforum.dto.UpdateThreadRequest;
import com.alphaforum.service.ThreadService;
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
public class ThreadController {

    private final ThreadService threadService;

    @GetMapping("/category/{categorySlug}")
    public Page<ThreadSummaryResponse> getThreadsByCategory(
            @PathVariable String categorySlug,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100));
        return threadService.getThreadsByCategory(categorySlug, pageable);
    }

    @GetMapping("/{slug}")
    public ThreadResponse getThreadBySlug(@PathVariable String slug) {
        return threadService.getThreadBySlug(slug);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ThreadResponse createThread(@Valid @RequestBody CreateThreadRequest request,
                                       Authentication authentication) {
        return threadService.createThread(request, authentication.getName());
    }

    @PutMapping("/{id}")
    public ThreadResponse updateThread(@PathVariable Long id,
                                       @Valid @RequestBody UpdateThreadRequest request,
                                       Authentication authentication) {
        return threadService.updateThread(id, request, authentication.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteThread(@PathVariable Long id, Authentication authentication) {
        threadService.deleteThread(id, authentication.getName());
    }

    @PatchMapping("/{id}/pin")
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    public ThreadResponse togglePin(@PathVariable Long id) {
        return threadService.togglePin(id);
    }

    @PatchMapping("/{id}/lock")
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    public ThreadResponse toggleLock(@PathVariable Long id) {
        return threadService.toggleLock(id);
    }
}
