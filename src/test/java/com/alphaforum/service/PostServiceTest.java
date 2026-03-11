package com.alphaforum.service;

import com.alphaforum.dto.CreatePostRequest;
import com.alphaforum.dto.PostResponse;
import com.alphaforum.dto.UpdatePostRequest;
import com.alphaforum.entity.Category;
import com.alphaforum.entity.ForumThread;
import com.alphaforum.entity.Post;
import com.alphaforum.entity.Role;
import com.alphaforum.entity.User;
import com.alphaforum.exception.ForbiddenException;
import com.alphaforum.exception.ResourceNotFoundException;
import com.alphaforum.repository.PostRepository;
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
class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private ThreadRepository threadRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private PostService postService;

    private User createUser(String username, Role role) {
        return User.builder()
                .id(UUID.randomUUID())
                .username(username)
                .email(username + "@test.com")
                .role(role)
                .build();
    }

    private ForumThread createThread(boolean locked) {
        User author = createUser("threadauthor", Role.USER);
        Category category = Category.builder().id(1L).name("General").slug("general").build();
        return ForumThread.builder()
                .id(1L)
                .title("Test Thread")
                .slug("test-thread")
                .content("Content")
                .isPinned(false)
                .isLocked(locked)
                .author(author)
                .category(category)
                .build();
    }

    private Post createPost(User author, ForumThread thread) {
        Post post = Post.builder()
                .id(1L)
                .content("Test post content")
                .author(author)
                .thread(thread)
                .build();
        post.setCreatedAt(Instant.now());
        post.setUpdatedAt(Instant.now());
        return post;
    }

    @Test
    void createPost_shouldCreateSuccessfully() {
        User author = createUser("testuser", Role.USER);
        ForumThread thread = createThread(false);
        CreatePostRequest request = new CreatePostRequest("Post content", 1L, null);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(author));
        when(threadRepository.findById(1L)).thenReturn(Optional.of(thread));
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> {
            Post p = invocation.getArgument(0);
            p.setId(1L);
            p.setCreatedAt(Instant.now());
            p.setUpdatedAt(Instant.now());
            return p;
        });

        PostResponse response = postService.createPost(request, "testuser");

        assertThat(response.getContent()).isEqualTo("Post content");
        assertThat(response.getAuthorUsername()).isEqualTo("testuser");
        verify(postRepository).save(any(Post.class));
    }

    @Test
    void createPost_shouldFailOnLockedThread() {
        User author = createUser("testuser", Role.USER);
        ForumThread thread = createThread(true);
        CreatePostRequest request = new CreatePostRequest("Post content", 1L, null);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(author));
        when(threadRepository.findById(1L)).thenReturn(Optional.of(thread));

        assertThatThrownBy(() -> postService.createPost(request, "testuser"))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("locked");
    }

    @Test
    void createPost_shouldFailWhenThreadNotFound() {
        User author = createUser("testuser", Role.USER);
        CreatePostRequest request = new CreatePostRequest("Post content", 999L, null);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(author));
        when(threadRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> postService.createPost(request, "testuser"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updatePost_shouldAllowAuthor() {
        User author = createUser("testuser", Role.USER);
        ForumThread thread = createThread(false);
        Post post = createPost(author, thread);
        UpdatePostRequest request = new UpdatePostRequest();
        request.setContent("Updated content");

        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(postRepository.save(any(Post.class))).thenReturn(post);

        PostResponse response = postService.updatePost(1L, request, "testuser");

        assertThat(response).isNotNull();
    }

    @Test
    void updatePost_shouldDenyNonAuthor() {
        User author = createUser("testuser", Role.USER);
        ForumThread thread = createThread(false);
        Post post = createPost(author, thread);
        UpdatePostRequest request = new UpdatePostRequest();
        request.setContent("Updated content");

        when(postRepository.findById(1L)).thenReturn(Optional.of(post));

        assertThatThrownBy(() -> postService.updatePost(1L, request, "otheruser"))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void deletePost_shouldAllowAuthor() {
        User author = createUser("testuser", Role.USER);
        ForumThread thread = createThread(false);
        Post post = createPost(author, thread);

        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(author));

        postService.deletePost(1L, "testuser");

        verify(postRepository).delete(post);
    }

    @Test
    void deletePost_shouldAllowAdmin() {
        User author = createUser("testuser", Role.USER);
        User admin = createUser("adminuser", Role.ADMIN);
        ForumThread thread = createThread(false);
        Post post = createPost(author, thread);

        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(userRepository.findByUsername("adminuser")).thenReturn(Optional.of(admin));

        postService.deletePost(1L, "adminuser");

        verify(postRepository).delete(post);
    }

    @Test
    void deletePost_shouldDenyRegularUser() {
        User author = createUser("testuser", Role.USER);
        User otherUser = createUser("otheruser", Role.USER);
        ForumThread thread = createThread(false);
        Post post = createPost(author, thread);

        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(userRepository.findByUsername("otheruser")).thenReturn(Optional.of(otherUser));

        assertThatThrownBy(() -> postService.deletePost(1L, "otheruser"))
                .isInstanceOf(ForbiddenException.class);
    }
}
