package com.miaoxing.community.repository;

import com.miaoxing.community.model.Feedback;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    // 按用户ID查询反馈
    Page<Feedback> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    // 按状态查询
    Page<Feedback> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);

    // 统计总数
    long countByStatus(String status);
}
