package com.alphaforum.service;

import com.alphaforum.dto.CreatePostRequest;
import com.alphaforum.dto.PostResponse;
import com.alphaforum.dto.UpdatePostRequest;
import com.alphaforum.entity.ForumThread;
import com.alphaforum.entity.Post;
import com.alphaforum.entity.Role;
import com.alphaforum.entity.User;
import com.alphaforum.exception.ForbiddenException;
import com.alphaforum.exception.ResourceNotFoundException;
import com.alphaforum.repository.PostRepository;
import com.alphaforum.repository.ThreadRepository;
import com.alphaforum.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final ThreadRepository threadRepository;
    private final UserRepository userRepository;

    public Page<PostResponse> getPostsByThread(Long threadId, Pageable pageable) {
        if (!threadRepository.existsById(threadId)) {
            throw new ResourceNotFoundException("Thread not found with id: " + threadId);
        }

        return postRepository.findByThreadIdOrderByCreatedAtAsc(threadId, pageable)
                .map(this::toResponse);
    }

    public PostResponse getPostById(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + id));
        return toResponse(post);
    }

    public PostResponse createPost(CreatePostRequest request, String username) {
        User author = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        ForumThread thread = threadRepository.findById(request.getThreadId())
                .orElseThrow(() -> new ResourceNotFoundException("Thread not found with id: " + request.getThreadId()));

        if (thread.getIsLocked()) {
            throw new ForbiddenException("Cannot post in a locked thread");
        }

        Post post = Post.builder()
                .content(request.getContent())
                .author(author)
                .thread(thread)
                .build();

        if (request.getParentPostId() != null) {
            Post parentPost = postRepository.findById(request.getParentPostId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent post not found with id: " + request.getParentPostId()));
            post.setParentPost(parentPost);
        }

        post = postRepository.save(post);
        return toResponse(post);
    }

    public PostResponse updatePost(Long id, UpdatePostRequest request, String username) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + id));

        if (!post.getAuthor().getUsername().equals(username)) {
            throw new ForbiddenException("You can only edit your own posts");
        }

        if (request.getContent() != null) {
            post.setContent(request.getContent());
        }

        post = postRepository.save(post);
        return toResponse(post);
    }

    public void deletePost(Long id, String username) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + id));

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        boolean isAuthor = post.getAuthor().getUsername().equals(username);
        boolean isModerator = user.getRole() == Role.MODERATOR || user.getRole() == Role.ADMIN;

        if (!isAuthor && !isModerator) {
            throw new ForbiddenException("You do not have permission to delete this post");
        }

        postRepository.delete(post);
    }

    private PostResponse toResponse(Post post) {
        return new PostResponse(
                post.getId(),
                post.getContent(),
                post.getAuthor().getUsername(),
                post.getAuthor().getDisplayName(),
                post.getThread().getId(),
                post.getParentPost() != null ? post.getParentPost().getId() : null,
                post.getCreatedAt(),
                post.getUpdatedAt()
        );
    }
}
