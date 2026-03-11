package com.alphaforum.repository;

import com.alphaforum.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    long countByAuthorId(UUID authorId);

    Page<Post> findByThreadIdOrderByCreatedAtAsc(Long threadId, Pageable pageable);

    Page<Post> findByAuthorId(UUID authorId, Pageable pageable);
}
