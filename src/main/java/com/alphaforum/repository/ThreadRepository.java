package com.alphaforum.repository;

import com.alphaforum.entity.ForumThread;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ThreadRepository extends JpaRepository<ForumThread, Long> {

    long countByAuthorId(UUID authorId);

    Page<ForumThread> findByCategoryIdOrderByIsPinnedDescCreatedAtDesc(Long categoryId, Pageable pageable);

    Optional<ForumThread> findBySlug(String slug);

    boolean existsByCategoryId(Long categoryId);

    boolean existsBySlug(String slug);
}
