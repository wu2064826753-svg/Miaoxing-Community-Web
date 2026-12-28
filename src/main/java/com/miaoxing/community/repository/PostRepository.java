package com.miaoxing.community.repository;

import com.miaoxing.community.model.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    // 按创建时间倒序分页查询
    Page<Post> findAllByOrderByCreatedAtDesc(Pageable pageable);

    // 按分类查询
    Page<Post> findByCategoryOrderByCreatedAtDesc(String category, Pageable pageable);

    // 按标签模糊查询
    @Query("SELECT p FROM Post p WHERE p.tags LIKE %:tag% ORDER BY p.createdAt DESC")
    Page<Post> findByTag(@Param("tag") String tag, Pageable pageable);

    // 按用户ID查询
    Page<Post> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    // 搜索帖子
    @Query("SELECT p FROM Post p WHERE p.title LIKE %:keyword% OR p.content LIKE %:keyword% ORDER BY p.createdAt DESC")
    Page<Post> search(@Param("keyword") String keyword, Pageable pageable);

    // 获取置顶帖子
    List<Post> findByIsTopTrueOrderByCreatedAtDesc();

    // 获取精华帖子
    Page<Post> findByIsEssenceTrueOrderByCreatedAtDesc(Pageable pageable);

    // 统计用户发帖数
    Long countByUserId(Long userId);
}