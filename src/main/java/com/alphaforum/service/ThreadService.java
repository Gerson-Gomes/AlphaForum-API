package com.alphaforum.service;

import com.alphaforum.dto.CreateThreadRequest;
import com.alphaforum.dto.ThreadResponse;
import com.alphaforum.dto.ThreadSummaryResponse;
import com.alphaforum.dto.UpdateThreadRequest;
import com.alphaforum.entity.Category;
import com.alphaforum.entity.ForumThread;
import com.alphaforum.entity.Role;
import com.alphaforum.entity.User;
import com.alphaforum.exception.ForbiddenException;
import com.alphaforum.exception.ResourceNotFoundException;
import com.alphaforum.repository.CategoryRepository;
import com.alphaforum.repository.ThreadRepository;
import com.alphaforum.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ThreadService {

    private final ThreadRepository threadRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public Page<ThreadSummaryResponse> getThreadsByCategory(String categorySlug, Pageable pageable) {
        Category category = categoryRepository.findBySlug(categorySlug)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with slug: " + categorySlug));

        return threadRepository.findByCategoryIdOrderByIsPinnedDescCreatedAtDesc(category.getId(), pageable)
                .map(this::toSummaryResponse);
    }

    public ThreadResponse getThreadBySlug(String slug) {
        ForumThread thread = threadRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Thread not found with slug: " + slug));
        return toResponse(thread);
    }

    public ThreadResponse createThread(CreateThreadRequest request, String username) {
        User author = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));

        String slug = generateUniqueSlug(request.getTitle());

        ForumThread thread = ForumThread.builder()
                .title(request.getTitle())
                .slug(slug)
                .content(request.getContent())
                .author(author)
                .category(category)
                .build();

        thread = threadRepository.save(thread);
        return toResponse(thread);
    }

    public ThreadResponse updateThread(Long id, UpdateThreadRequest request, String username) {
        ForumThread thread = threadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Thread not found with id: " + id));

        if (!thread.getAuthor().getUsername().equals(username)) {
            throw new ForbiddenException("You can only edit your own threads");
        }

        if (request.getTitle() != null) {
            thread.setTitle(request.getTitle());
        }

        if (request.getContent() != null) {
            thread.setContent(request.getContent());
        }

        thread = threadRepository.save(thread);
        return toResponse(thread);
    }

    public void deleteThread(Long id, String username) {
        ForumThread thread = threadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Thread not found with id: " + id));

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        boolean isAuthor = thread.getAuthor().getUsername().equals(username);
        boolean isModerator = user.getRole() == Role.MODERATOR || user.getRole() == Role.ADMIN;

        if (!isAuthor && !isModerator) {
            throw new ForbiddenException("You do not have permission to delete this thread");
        }

        threadRepository.delete(thread);
    }

    public ThreadResponse togglePin(Long id) {
        ForumThread thread = threadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Thread not found with id: " + id));

        thread.setIsPinned(!thread.getIsPinned());
        thread = threadRepository.save(thread);
        return toResponse(thread);
    }

    public ThreadResponse toggleLock(Long id) {
        ForumThread thread = threadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Thread not found with id: " + id));

        thread.setIsLocked(!thread.getIsLocked());
        thread = threadRepository.save(thread);
        return toResponse(thread);
    }

    private ThreadResponse toResponse(ForumThread thread) {
        return new ThreadResponse(
                thread.getId(),
                thread.getTitle(),
                thread.getSlug(),
                thread.getContent(),
                thread.getIsPinned(),
                thread.getIsLocked(),
                thread.getAuthor().getUsername(),
                thread.getAuthor().getDisplayName(),
                thread.getCategory().getId(),
                thread.getCategory().getName(),
                thread.getCategory().getSlug(),
                thread.getCreatedAt(),
                thread.getUpdatedAt()
        );
    }

    private ThreadSummaryResponse toSummaryResponse(ForumThread thread) {
        return new ThreadSummaryResponse(
                thread.getId(),
                thread.getTitle(),
                thread.getSlug(),
                thread.getIsPinned(),
                thread.getIsLocked(),
                thread.getAuthor().getUsername(),
                thread.getAuthor().getDisplayName(),
                thread.getCreatedAt(),
                thread.getUpdatedAt()
        );
    }

    private String generateUniqueSlug(String title) {
        String baseSlug = generateSlug(title);
        String slug = baseSlug;

        if (threadRepository.existsBySlug(slug)) {
            String hash = Integer.toHexString(title.hashCode()).substring(0, Math.min(6, Integer.toHexString(title.hashCode()).length()));
            slug = baseSlug + "-" + hash;
        }

        if (threadRepository.existsBySlug(slug)) {
            slug = baseSlug + "-" + UUID.randomUUID().toString().substring(0, 8);
        }

        return slug;
    }

    private String generateSlug(String title) {
        String normalized = Normalizer.normalize(title, Normalizer.Form.NFD);
        return normalized.replaceAll("[^\\p{ASCII}]", "")
                .toLowerCase(Locale.ENGLISH)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }
}
