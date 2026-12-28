package com.miaoxing.community.repository;

import com.miaoxing.community.model.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    // 按帖子ID查询评论
    Page<Comment> findByPostIdOrderByCreatedAtDesc(Long postId, Pageable pageable);

    // 按用户ID查询评论
    Page<Comment> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    // 统计帖子评论数
    Long countByPostId(Long postId);

    // 统计用户评论数
    Long countByUserId(Long userId);
}