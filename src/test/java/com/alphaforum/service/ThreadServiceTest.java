package com.alphaforum.service;

import com.alphaforum.dto.CreateThreadRequest;
import com.alphaforum.dto.ThreadResponse;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ThreadServiceTest {

    @Mock
    private ThreadRepository threadRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ThreadService threadService;

    private User createUser(String username, Role role) {
        return User.builder()
                .id(UUID.randomUUID())
                .username(username)
                .email(username + "@test.com")
                .role(role)
                .build();
    }

    private Category createCategory() {
        Category cat = Category.builder()
                .id(1L)
                .name("General")
                .slug("general")
                .build();
        cat.setCreatedAt(Instant.now());
        cat.setUpdatedAt(Instant.now());
        return cat;
    }

    private ForumThread createThread(User author, Category category) {
        ForumThread thread = ForumThread.builder()
                .id(1L)
                .title("Test Thread")
                .slug("test-thread")
                .content("Test content")
                .isPinned(false)
                .isLocked(false)
                .author(author)
                .category(category)
                .build();
        thread.setCreatedAt(Instant.now());
        thread.setUpdatedAt(Instant.now());
        return thread;
    }

    @Test
    void createThread_shouldCreateSuccessfully() {
        User author = createUser("testuser", Role.USER);
        Category category = createCategory();
        CreateThreadRequest request = new CreateThreadRequest("Test Thread", "Content here", 1L);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(author));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(threadRepository.existsBySlug(any())).thenReturn(false);
        when(threadRepository.save(any(ForumThread.class))).thenAnswer(invocation -> {
            ForumThread t = invocation.getArgument(0);
            t.setId(1L);
            t.setCreatedAt(Instant.now());
            t.setUpdatedAt(Instant.now());
            return t;
        });

        ThreadResponse response = threadService.createThread(request, "testuser");

        assertThat(response.getTitle()).isEqualTo("Test Thread");
        assertThat(response.getAuthorUsername()).isEqualTo("testuser");
        verify(threadRepository).save(any(ForumThread.class));
    }

    @Test
    void createThread_shouldThrowWhenCategoryNotFound() {
        User author = createUser("testuser", Role.USER);
        CreateThreadRequest request = new CreateThreadRequest("Title", "Content", 999L);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(author));
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> threadService.createThread(request, "testuser"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Category");
    }

    @Test
    void updateThread_shouldAllowAuthor() {
        User author = createUser("testuser", Role.USER);
        Category category = createCategory();
        ForumThread thread = createThread(author, category);
        UpdateThreadRequest request = new UpdateThreadRequest();
        request.setTitle("Updated Title");

        when(threadRepository.findById(1L)).thenReturn(Optional.of(thread));
        when(threadRepository.save(any(ForumThread.class))).thenReturn(thread);

        ThreadResponse response = threadService.updateThread(1L, request, "testuser");

        assertThat(response).isNotNull();
    }

    @Test
    void updateThread_shouldDenyNonAuthor() {
        User author = createUser("testuser", Role.USER);
        Category category = createCategory();
        ForumThread thread = createThread(author, category);
        UpdateThreadRequest request = new UpdateThreadRequest();
        request.setTitle("Updated Title");

        when(threadRepository.findById(1L)).thenReturn(Optional.of(thread));

        assertThatThrownBy(() -> threadService.updateThread(1L, request, "otheruser"))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void deleteThread_shouldAllowAuthor() {
        User author = createUser("testuser", Role.USER);
        Category category = createCategory();
        ForumThread thread = createThread(author, category);

        when(threadRepository.findById(1L)).thenReturn(Optional.of(thread));
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(author));

        threadService.deleteThread(1L, "testuser");

        verify(threadRepository).delete(thread);
    }

    @Test
    void deleteThread_shouldAllowModerator() {
        User author = createUser("testuser", Role.USER);
        User moderator = createUser("moduser", Role.MODERATOR);
        Category category = createCategory();
        ForumThread thread = createThread(author, category);

        when(threadRepository.findById(1L)).thenReturn(Optional.of(thread));
        when(userRepository.findByUsername("moduser")).thenReturn(Optional.of(moderator));

        threadService.deleteThread(1L, "moduser");

        verify(threadRepository).delete(thread);
    }

    @Test
    void deleteThread_shouldDenyRegularUser() {
        User author = createUser("testuser", Role.USER);
        User otherUser = createUser("otheruser", Role.USER);
        Category category = createCategory();
        ForumThread thread = createThread(author, category);

        when(threadRepository.findById(1L)).thenReturn(Optional.of(thread));
        when(userRepository.findByUsername("otheruser")).thenReturn(Optional.of(otherUser));

        assertThatThrownBy(() -> threadService.deleteThread(1L, "otheruser"))
                .isInstanceOf(ForbiddenException.class);
    }
}
